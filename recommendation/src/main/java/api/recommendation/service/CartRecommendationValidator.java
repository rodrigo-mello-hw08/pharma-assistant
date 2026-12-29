package api.recommendation.service;

import api.recommendation.controller.response.CartRecommendationResponse;
import api.recommendation.domain.RecommendationType;
import api.recommendation.service.CatalogClient.Product;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class CartRecommendationValidator {
    Optional<CartRecommendationResponse> validate(RecommendationChoice choice, List<Product> cart,
                                                  List<Product> products, List<String> documents) {
        if (choice == null || choice.type() == null || !hasEvidence(choice.evidence(), documents)) {
            return Optional.empty();
        }
        Product origin = find(cart, choice.cartProductId());
        Product target = find(products, choice.productId());
        if (origin == null || target == null || origin.id() == target.id()) {
            return Optional.empty();
        }

        boolean targetInCart = find(cart, target.id()) != null;
        String message = choice.type() == RecommendationType.SAFETY_ALERT
                ? safetyAlert(origin, target, choice.evidence(), targetInCart)
                : commercialMessage(choice, origin, target, targetInCart);
        if (message == null || message.isBlank() || message.length() > 100) {
            return Optional.empty();
        }
        return Optional.of(new CartRecommendationResponse(choice.type(), message));
    }

    private boolean hasEvidence(String evidence, List<String> documents) {
        return evidence != null && !evidence.isBlank() && documents.stream().anyMatch(text -> text.contains(evidence));
    }

    private String commercialMessage(RecommendationChoice choice, Product origin, Product target, boolean targetInCart) {
        if (targetInCart || "MEDICATION".equals(target.category())) {
            return null;
        }
        if (choice.type() == RecommendationType.COST_BENEFIT && target.price().compareTo(origin.price()) >= 0) {
            return null;
        }
        String template = choice.message();
        return template != null && template.contains("{produto}") ? template.replace("{produto}", target.name()) : null;
    }

    private static Product find(List<Product> products, Long id) {
        return id == null ? null : products.stream().filter(p -> p.id() == id)
                .findFirst()
                .orElse(null);
    }

    private static String safetyAlert(Product origin, Product target, String evidence, boolean targetInCart) {
        if (!targetInCart) {
            return null;
        }
        String first = Objects.toString(origin.activeIngredient(), "").toLowerCase(Locale.ROOT);
        String second = Objects.toString(target.activeIngredient(), "").toLowerCase(Locale.ROOT);
        String line = evidence.toLowerCase(Locale.ROOT).trim();
        if (first.isBlank() || second.isBlank() || !line.startsWith("|") || !line.endsWith("|")
                || line.contains("\n") || !line.contains("safety_alert:") || !line.contains(first)
                || !line.contains(second)) {
            return null;
        }
        if (first.equals(second) && line.contains("duplicidade")) {
            return "Possível duplicidade de princípio ativo: " + first + ". Consulte um farmacêutico.";
        }
        if (!first.equals(second) && line.contains("uso concomitante de aines")) {
            return "O carrinho contém dois anti-inflamatórios. Consulte um farmacêutico antes de usá-los juntos.";
        }
        return null;
    }
}
