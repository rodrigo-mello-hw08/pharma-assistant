package api.recommendation.controller.response;

import api.recommendation.domain.RecommendationType;

public record CartRecommendationResponse(RecommendationType type, String message) {}
