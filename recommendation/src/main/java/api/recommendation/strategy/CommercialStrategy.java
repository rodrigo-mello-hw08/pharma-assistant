package api.recommendation.strategy;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;
import api.recommendation.domain.ProductCategory;
import java.util.List;

public class CommercialStrategy implements RecommendationStrategy {
    private static final String PRODUCT_PLACEHOLDER = "{produto}";

    @Override
    public boolean hasEvidence(String evidence, List<String> documents) {
        String plainEvidence = evidence.replace("**", "");
        return !plainEvidence.isBlank()
                && documents.stream().anyMatch(text -> text.replace("**", "").contains(plainEvidence));
    }

    @Override
    public String message(RecommendationChoice choice, Product origin, Product target, boolean targetInCart) {
        if (targetInCart || target.category() == ProductCategory.MEDICATION) {
            return null;
        }
        String template = choice.message();
        if (template == null || !template.contains(PRODUCT_PLACEHOLDER)) {
            return null;
        }
        return template.replace(PRODUCT_PLACEHOLDER, target.name());
    }
}
