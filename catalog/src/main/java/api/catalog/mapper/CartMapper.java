package api.catalog.mapper;

import api.catalog.controller.request.ModifyCartRequest;
import api.catalog.controller.request.NewCartRequest;
import api.catalog.controller.response.CartResponse;
import api.catalog.domain.Cart;
import api.catalog.domain.CartItems;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CartMapper {
    private final ProductMapper productMapper;

    public CartItems toDomain(NewCartRequest request) {
        return new CartItems(request.productIds());
    }

    public CartItems toDomain(ModifyCartRequest request) {
        return new CartItems(request.productIds());
    }

    public CartResponse toResponse(Cart cart, BigDecimal total) {
        return new CartResponse(cart.getId(), cart.getCustomer().getId(),
                cart.getProducts().stream().map(productMapper::toResponse).toList(), total);
    }
}
