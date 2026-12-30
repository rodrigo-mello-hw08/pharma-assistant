package api.recommendation.domain;

public record RecommendationChoice(RecommendationType type, Long cartProductId, Long productId,
                            String evidence, String message) {}
