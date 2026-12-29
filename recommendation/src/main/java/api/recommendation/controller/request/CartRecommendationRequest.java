package api.recommendation.controller.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CartRecommendationRequest(
        @NotNull @Positive Long cartId,
        @NotNull List<@NotNull @Positive Long> products) {}
