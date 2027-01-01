package com.monji.loveable.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageRequestDto(
        @NotBlank
        @Size(max = 10_000)
        String content
) {

}
