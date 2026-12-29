package api.catalog.controller.response;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(Long id, Long userId, List<ProductResponse> products, BigDecimal total) {
}
