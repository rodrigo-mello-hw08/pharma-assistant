package api.recommendation.controller;

import api.recommendation.controller.request.CartRecommendationRequest;
import api.recommendation.controller.response.CartRecommendationResponse;
import api.recommendation.service.CartRecommendationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CartRecommendationController {
    private final CartRecommendationService service;

    @PostMapping("/recommendation/cart")
    public ResponseEntity<CartRecommendationResponse> recommend(
            @RequestHeader("X-User-Id") @Positive long userId,
            @Valid @RequestBody CartRecommendationRequest request) {
        return service.recommend(userId, request.cartId(), request.products())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
