package api.catalog.repository;

import api.catalog.domain.Product;
import api.catalog.domain.ProductSearch;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductSpecifications {
    private ProductSpecifications() {
    }

    public static Specification<Product> matching(ProductSearch filters) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filters.ids() != null) {
                predicates.add(root.get("id").in(filters.ids()));
            }
            if (filters.category() != null) {
                predicates.add(builder.equal(root.get("category"), filters.category()));
            }
            if (filters.name() != null) {
                predicates.add(builder.like(builder.lower(root.get("name")), contains(filters.name()), '!'));
            }
            if (filters.activeIngredient() != null) {
                predicates.add(builder.like(builder.lower(root.get("activeIngredient")), contains(filters.activeIngredient()), '!'));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String contains(String text) {
        String literal = text.toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + literal + "%";
    }
}
