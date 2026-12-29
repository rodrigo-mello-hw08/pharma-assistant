package api.recommendation.service;

import api.recommendation.domain.RecommendationType;

record RecommendationChoice(RecommendationType type, Long cartProductId, Long productId,
                            String evidence, String message) {}
