package api.recommendation.rag;

import api.recommendation.domain.Product;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

@Component
public class DuplicateIngredientRules {
    private static final String DUPLICATE_CLASSIFICATION = "SAFETY_ALERT: possível duplicidade de princípio ativo";
    private volatile Map<String, String> evidenceByIngredient = Map.of();

    public void load(List<Document> documents) {
        Map<String, String> rules = new HashMap<>();
        for (Document document : documents) {
            indexDocument(document.getText(), rules);
        }
        evidenceByIngredient = Map.copyOf(rules);
    }

    public Optional<String> evidenceFor(String ingredient) {
        return Optional.ofNullable(evidenceByIngredient.get(ingredient));
    }

    private void indexDocument(String text, Map<String, String> rules) {
        List<String> lines = text.lines().toList();
        if (lines.isEmpty() || !lines.getFirst().strip().equals("---")) {
            return;
        }
        List<String> header = lines.stream().skip(1).takeWhile(line -> !line.strip().equals("---")).toList();
        if (!header.contains("type: MEDICATION_KNOWLEDGE")) {
            return;
        }
        String ingredient = header.stream()
                .filter(line -> line.startsWith("activeIngredient:"))
                .map(line -> line.substring("activeIngredient:".length()))
                .map(Product::normalizeIngredient)
                .findFirst().orElse("");
        if (ingredient.isEmpty()) {
            return;
        }
        lines.stream().skip(header.size() + 2L)
                .filter(this::isDuplicateRule)
                .findFirst().ifPresent(line -> rules.put(ingredient, line));
    }

    private boolean isDuplicateRule(String line) {
        String[] cells = line.strip().split("\\|", -1);
        return cells.length == 4 && cells[0].isEmpty() && cells[3].isEmpty()
                && cells[2].strip().equals(DUPLICATE_CLASSIFICATION);
    }
}
