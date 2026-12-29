package api.catalog.domain;

import java.util.List;

public record CartItems(List<Long> productIds) {
}
