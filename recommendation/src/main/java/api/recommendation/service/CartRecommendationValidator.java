package api.recommendation.service;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;
import api.recommendation.domain.RecommendationType;
import api.recommendation.domain.api.CartRecommendationResponse;
import api.recommendation.strategy.CommercialStrategy;
import api.recommendation.strategy.CostBenefitStrategy;
import api.recommendation.strategy.RecommendationStrategy;
import api.recommendation.strategy.SafetyAlertStrategy;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class CartRecommendationValidator {
    private static final int MAX_MESSAGE_LENGTH = 100;
    private final CommercialStrategy commercial = new CommercialStrategy();
    private final CostBenefitStrategy costBenefit = new CostBenefitStrategy();
    private final SafetyAlertStrategy safetyAlert = new SafetyAlertStrategy();

    Optional<CartRecommendationResponse> validate(RecommendationChoice choice, List<Product> cart,
                                                  List<Product> products, List<String> documents) {
        if (choice == null || choice.type() == null || choice.evidence() == null || choice.evidence().isBlank()) {
            return Optional.empty();
        }
        RecommendationStrategy strategy = strategyFor(choice.type());
        if (!strategy.hasEvidence(choice.evidence(), documents)) {
            return Optional.empty();
        }
        Product origin = find(cart, choice.cartProductId());
        Product target = find(products, choice.productId());
        if (origin == null || target == null || origin.id() == target.id()) {
            return Optional.empty();
        }

        boolean targetInCart = find(cart, target.id()) != null;
        String message = strategy.message(choice, origin, target, targetInCart);
        if (message == null || message.isBlank() || message.length() > MAX_MESSAGE_LENGTH) {
            return Optional.empty();
        }
        return Optional.of(new CartRecommendationResponse(choice.type(), message));
    }

    private RecommendationStrategy strategyFor(RecommendationType type) {
        return switch (type) {
            case COMPLEMENTARY, ALTERNATIVE -> commercial;
            case COST_BENEFIT -> costBenefit;
            case SAFETY_ALERT -> safetyAlert;
        };
    }

    private static Product find(List<Product> products, Long id) {
        return id == null ? null : products.stream().filter(p -> p.id() == id)
                .findFirst()
                .orElse(null);
    }
}
