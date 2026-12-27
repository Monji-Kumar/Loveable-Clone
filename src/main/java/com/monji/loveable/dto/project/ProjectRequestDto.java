package com.monji.loveable.dto.project;

import com.monji.loveable.dto.UserDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ProjectRequestDto(
    @NotBlank
    @Size(max = 100)
    String name,

    @Size(max = 255)
    String description
) {
}
