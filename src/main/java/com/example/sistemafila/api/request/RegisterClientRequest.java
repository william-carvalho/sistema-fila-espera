package com.example.sistemafila.api.request;

import com.example.sistemafila.domain.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterClientRequest(
        @NotBlank String name,
        @NotBlank String category,
        @NotNull Priority priority,
        @NotBlank String contact
) {
}
