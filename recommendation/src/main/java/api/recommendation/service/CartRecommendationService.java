package api.recommendation.service;

import api.recommendation.controller.response.CartRecommendationResponse;
import api.recommendation.service.CatalogClient.Product;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class CartRecommendationService {
    private final CatalogClient catalog;
    private final VectorStore store;
    private final ChatClient chat;
    private final ObjectMapper json;
    private final CartRecommendationValidator validator;

    public Optional<CartRecommendationResponse> recommend(long userId, long cartId, List<Long> expectedIds) {
        List<Product> cart = catalog.cart(userId, cartId).stream().distinct().toList();
        Set<Long> actualIds = cart.stream().map(Product::id).collect(Collectors.toSet());
        if (!actualIds.equals(Set.copyOf(expectedIds))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (cart.isEmpty()) {
            return Optional.empty();
        }

        List<Product> products = catalog.products(userId);
        try {
            List<String> documents = retrieveDocuments(cart);
            if (documents.isEmpty()) {
                return Optional.empty();
            }
            RecommendationChoice choice = requestChoice(cart, products, documents);
            return validator.validate(choice, cart, products, documents);
        } catch (RuntimeException failure) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha no serviço de recomendação.", failure);
        }
    }

    private List<String> retrieveDocuments(List<Product> cart) {
        String query = cart.stream()
                .map(product -> String.join(" ", product.name(), product.category(),
                        Objects.toString(product.activeIngredient(), "")))
                .collect(Collectors.joining("; "));
        return store.similaritySearch(query).stream().map(Document::getText).toList();
    }

    private RecommendationChoice requestChoice(List<Product> cart, List<Product> products, List<String> documents) {
        var context = Map.of("carrinho", cart, "catalogo", products, "documentos", documents);
        return chat.prompt().user(json.writeValueAsString(context)).call().entity(RecommendationChoice.class);
    }
}
