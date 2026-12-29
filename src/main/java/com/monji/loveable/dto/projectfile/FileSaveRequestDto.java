package com.monji.loveable.dto.projectfile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FileSaveRequestDto(
        @NotNull
        @Size(max = 1_000_000)
        String content
) {
}
