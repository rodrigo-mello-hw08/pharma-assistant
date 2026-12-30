package api.recommendation.domain.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartRecommendationRequest(@NotNull @Positive Long cartId) {}
