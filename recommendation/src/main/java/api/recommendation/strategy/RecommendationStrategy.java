package api.recommendation.strategy;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;
import java.util.List;

public interface RecommendationStrategy {
    boolean hasEvidence(String evidence, List<String> documents);

    String message(RecommendationChoice choice, Product origin, Product target, boolean targetInCart);
}
