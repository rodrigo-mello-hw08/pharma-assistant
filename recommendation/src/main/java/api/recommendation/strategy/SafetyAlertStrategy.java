package api.recommendation.strategy;

import api.recommendation.domain.Product;
import api.recommendation.domain.RecommendationChoice;
import java.util.List;
import java.util.Locale;

public class SafetyAlertStrategy implements RecommendationStrategy {
    private static final String ALERT_MARKER = "safety_alert:";
    private static final String DUPLICATE_INGREDIENT = "duplicidade";
    private static final String CONCURRENT_NSAIDS = "uso concomitante de aines";

    @Override
    public boolean hasEvidence(String evidence, List<String> documents) {
        return documents.stream().anyMatch(text -> text.contains(evidence));
    }

    @Override
    public String message(RecommendationChoice choice, Product origin, Product target, boolean targetInCart) {
        if (!targetInCart) {
            return null;
        }
        String first = origin.normalizedIngredient();
        String second = target.normalizedIngredient();
        String line = choice.evidence().toLowerCase(Locale.ROOT).trim();
        if (first.isBlank() || second.isBlank() || !line.startsWith("|") || !line.endsWith("|")
                || line.contains("\n") || !line.contains(ALERT_MARKER) || !line.contains(first)
                || !line.contains(second)) {
            return null;
        }
        if (first.equals(second) && line.contains(DUPLICATE_INGREDIENT)) {
            return "Possível duplicidade de princípio ativo: " + first + ". Consulte um farmacêutico.";
        }
        if (!first.equals(second) && line.contains(CONCURRENT_NSAIDS)) {
            return "O carrinho contém dois anti-inflamatórios. Consulte um farmacêutico antes de usá-los juntos.";
        }
        return null;
    }
}
