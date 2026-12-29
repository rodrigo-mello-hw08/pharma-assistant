package api.catalog.mapper;

import api.catalog.controller.response.ProductResponse;
import api.catalog.domain.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getCategory().name(), product.getActiveIngredient(), product.getImage());
    }
}
