package api.catalog.controller.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ModifyCartRequest(
        @NotNull(message = "productIds é obrigatório.")
        List<@NotNull(message = "productIds deve conter apenas IDs preenchidos.")
             @Positive(message = "productIds deve conter apenas IDs positivos.") Long> productIds) {
}
