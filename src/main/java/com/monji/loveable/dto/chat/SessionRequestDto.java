package com.monji.loveable.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SessionRequestDto(
        @NotBlank
        @Size(max = 255)
        String title
) {
}
