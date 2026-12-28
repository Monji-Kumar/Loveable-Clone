package com.monji.loveable.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequestDto(
    @NotBlank
    @Size(max = 100)
    String name,

    @Size(max = 255)
    String description
) {
}
