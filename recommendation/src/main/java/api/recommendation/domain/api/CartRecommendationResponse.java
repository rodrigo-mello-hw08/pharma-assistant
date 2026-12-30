package api.recommendation.domain.api;

import api.recommendation.domain.RecommendationType;

public record CartRecommendationResponse(RecommendationType type, String message) {}
