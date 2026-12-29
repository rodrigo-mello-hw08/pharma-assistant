package api.catalog.mapper;

import api.catalog.controller.response.ProductResponse;
import api.catalog.domain.Product;
import api.catalog.domain.ProductCategory;
import api.catalog.domain.ProductSearch;
import api.catalog.controller.request.ProductSearchRequest;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductSearch toDomain(ProductSearchRequest request) {
        ProductCategory category = request.category() == null ? null
                : ProductCategory.valueOf(request.category().toUpperCase(Locale.ROOT));
        return new ProductSearch(request.name(), request.id(), category, request.activeIngredient());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getCategory().name(), product.getActiveIngredient(), product.getImage());
    }
}
