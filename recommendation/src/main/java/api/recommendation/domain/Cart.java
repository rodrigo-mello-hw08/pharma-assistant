package api.recommendation.domain;

import java.math.BigDecimal;
import java.util.List;

public record Cart(long id, long userId, List<Product> products, BigDecimal total) {}
