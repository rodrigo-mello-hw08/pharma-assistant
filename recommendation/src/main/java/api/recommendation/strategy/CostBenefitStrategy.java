package api.recommendation.strategy;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;

public class CostBenefitStrategy extends CommercialStrategy {
    @Override
    public String message(RecommendationChoice choice, Product origin, Product target, boolean targetInCart) {
        if (target.price().compareTo(origin.price()) >= 0) {
            return null;
        }
        return super.message(choice, origin, target, targetInCart);
    }
}
