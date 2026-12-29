package api.catalog.domain;

import java.util.List;

public record ProductSearch(String name, List<Long> ids, ProductCategory category, String activeIngredient) {
}
