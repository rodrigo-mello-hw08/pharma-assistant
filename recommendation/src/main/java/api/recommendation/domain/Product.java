package api.recommendation.domain;

import java.math.BigDecimal;

public record Product(long id, String name, String description, ProductCategory category,
                      String activeIngredient, BigDecimal price, String image) {
    public static String normalizeIngredient(String ingredient) {
        return ingredient == null ? "" : ingredient.strip().toLowerCase(java.util.Locale.ROOT);
    }

    public String normalizedIngredient() {
        return normalizeIngredient(activeIngredient);
    }
}
