package api.catalog.controller.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @JsonProperty("login")
        @NotBlank(message = "login deve ser preenchido.")
        @Size(max = 255, message = "login deve ter até 255 caracteres.")
        String username,
        @NotBlank(message = "password deve ser preenchido.")
        @Size(max = 255, message = "password deve ter até 255 caracteres.")
        String password) {
}
