package api.catalog.controller;

import api.catalog.controller.response.ProductResponse;
import api.catalog.mapper.ProductMapper;
import api.catalog.service.ProductService;
import jakarta.validation.constraints.Positive;
import api.catalog.controller.request.ProductSearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService products;
    private final ProductMapper mapper;

    @GetMapping
    public List<ProductResponse> list(@RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId) {
        return products.list(userId).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse get(
            @RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId,
            @PathVariable @Positive(message = "id deve ser positivo.") Long id) {
        return mapper.toResponse(products.get(userId, id));
    }

    @GetMapping("/search")
    public List<ProductResponse> search(
            @RequestHeader("X-User-Id") @Positive(message = "X-User-Id deve ser positivo.") Long userId,
            @Valid @ModelAttribute ProductSearchRequest request) {
        return products.search(userId, mapper.toDomain(request)).stream().map(mapper::toResponse).toList();
    }
}
