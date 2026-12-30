package api.recommendation.service;

import api.recommendation.domain.api.CartRecommendationResponse;
import api.recommendation.ai.RecommendationModelClient;
import api.recommendation.domain.Product;
import api.recommendation.domain.ProductCategory;
import api.recommendation.domain.RecommendationType;
import api.recommendation.domain.RecommendationChoice;
import api.recommendation.rag.CartDocumentRetriever;
import api.recommendation.rag.DuplicateIngredientRules;
import api.recommendation.tools.CatalogTools;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CartRecommendationService {
    private final CatalogTools catalog;
    private final CartDocumentRetriever retriever;
    private final RecommendationModelClient model;
    private final CartRecommendationValidator validator;
    private final DuplicateIngredientRules duplicateIngredientRules;

    public Optional<CartRecommendationResponse> recommend(long userId, long cartId) {
        List<Product> cart = catalog.readCart(userId, cartId).stream().distinct().toList();
        if (cart.isEmpty()) {
            return Optional.empty();
        }

        var alert = findDuplicateIngredientAlert(cart);
        if (alert.isPresent()) {
            return alert;
        }

        List<Product> products = catalog.listCatalog(userId);
        try {
            List<String> documents = retriever.retrieveDocuments(cart);
            if (documents.isEmpty()) {
                return Optional.empty();
            }
            RecommendationChoice choice = model.requestChoice(cart, products, documents);
            return validator.validate(choice, cart, products, documents);
        } catch (RuntimeException failure) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha no serviço de recomendação.", failure);
        }
    }

    private Optional<CartRecommendationResponse> findDuplicateIngredientAlert(List<Product> cart) {
        Map<String, Product> firstByIngredient = new HashMap<>();
        for (Product product : cart) {
            String ingredient = product.normalizedIngredient();
            if (product.category() != ProductCategory.MEDICATION || ingredient.isEmpty()) {
                continue;
            }
            Product first = firstByIngredient.putIfAbsent(ingredient, product);
            if (first == null || first.id() == product.id()) {
                continue;
            }
            var evidence = duplicateIngredientRules.evidenceFor(ingredient);
            if (evidence.isPresent()) {
                var choice = new RecommendationChoice(RecommendationType.SAFETY_ALERT, first.id(), product.id(),
                        evidence.get(), null);
                var alert = validator.validate(choice, cart, cart, List.of(evidence.get()));
                if (alert.isPresent()) {
                    return alert;
                }
            }
        }
        return Optional.empty();
    }
}
