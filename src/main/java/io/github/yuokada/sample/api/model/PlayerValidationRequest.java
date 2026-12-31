package io.github.yuokada.sample.api.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlayerValidationRequest(
    @NotBlank @Size(min = 4, max = 64) String name
) {
}
