package api.catalog.service;

import api.catalog.controller.response.CartResponse;
import api.catalog.domain.Cart;
import api.catalog.domain.CartItems;
import api.catalog.domain.Product;
import api.catalog.exception.RegistroNaoEncontradoException;
import api.catalog.mapper.CartMapper;
import api.catalog.repository.CartRepository;
import api.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository carts;
    private final ProductRepository products;
    private final UserService users;
    private final CartMapper mapper;

    @Transactional(readOnly = true)
    public CartResponse get(Long userId, Long id) {
        users.requireUser(userId);
        Cart cart = carts.findByIdAndCustomerId(id, userId).orElseThrow(CartService::cartNotFound);
        return response(cart);
    }

    @Transactional
    public CartResponse create(Long userId, CartItems items) {
        Cart cart = new Cart(users.requireUser(userId));
        cart.replaceProducts(resolveProducts(items));
        return response(carts.save(cart));
    }

    @Transactional
    public CartResponse replace(Long userId, Long id, CartItems items) {
        users.requireUser(userId);
        Cart cart = carts.findForUpdateByIdAndCustomerId(id, userId).orElseThrow(CartService::cartNotFound);
        cart.replaceProducts(resolveProducts(items));
        return response(cart);
    }

    private List<Product> resolveProducts(CartItems items) {
        Map<Long, Product> byId = new HashMap<>();
        products.findAllById(items.productIds()).forEach(product -> byId.put(product.getId(), product));
        List<Product> ordered = new ArrayList<>();
        for (Long id : items.productIds()) {
            Product product = byId.get(id);
            if (product == null) {
                throw new RegistroNaoEncontradoException("Produto " + id + " não encontrado.");
            }
            ordered.add(product);
        }
        return ordered;
    }

    private CartResponse response(Cart cart) {
        BigDecimal total = cart.getProducts().stream().map(Product::getPrice)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return mapper.toResponse(cart, total);
    }

    private static RegistroNaoEncontradoException cartNotFound() {
        return new RegistroNaoEncontradoException("Carrinho não encontrado.");
    }
}
