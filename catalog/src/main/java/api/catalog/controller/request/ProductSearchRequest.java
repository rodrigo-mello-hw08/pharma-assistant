package api.catalog.controller.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProductSearchRequest(
        @Size(min = 3, message = "name deve ter pelo menos 3 caracteres.") String name,
        @Size(min = 1, message = "id deve conter um inteiro positivo.")
        List<@NotNull(message = "id deve ser preenchido.") @Positive(message = "id deve ser positivo.") Long> id,
        @Pattern(regexp = "(?i)MEDICATION|SKINCARE|HYGIENE", message = "category deve ser MEDICATION, SKINCARE ou HYGIENE.") String category,
        @Size(min = 3, message = "activeIngredient deve ter pelo menos 3 caracteres.") String activeIngredient) {
    public ProductSearchRequest {
        name = name == null ? null : name.strip();
        category = category == null ? null : category.strip();
        activeIngredient = activeIngredient == null ? null : activeIngredient.strip();
    }
}
