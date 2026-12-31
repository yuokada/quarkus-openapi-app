package io.github.yuokada.sample.api.model;

import java.util.List;

public record PlayerValidationError(String error, List<String> fields) {
}
