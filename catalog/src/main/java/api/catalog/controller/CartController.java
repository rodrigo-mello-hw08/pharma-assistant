package api.catalog.controller;

import api.catalog.controller.request.ModifyCartRequest;
import api.catalog.controller.request.NewCartRequest;
import api.catalog.controller.response.CartResponse;
import api.catalog.mapper.CartMapper;
import api.catalog.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService carts;
    private final CartMapper mapper;

    @GetMapping("/{id}")
    public CartResponse get(
            @RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId,
            @PathVariable @Positive(message = "id deve ser positivo.") Long id) {
        return carts.get(userId, id);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<CartResponse> create(
            @RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId,
            @Valid @RequestBody NewCartRequest request) {
        CartResponse cart = carts.create(userId, mapper.toDomain(request));
        return ResponseEntity.created(URI.create("/cart/" + cart.id())).body(cart);
    }

    @PutMapping("/{id}")
    public CartResponse replace(
            @RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId,
            @PathVariable @Positive(message = "id deve ser positivo.") Long id,
            @Valid @RequestBody ModifyCartRequest request) {
        return carts.replace(userId, id, mapper.toDomain(request));
    }
}
