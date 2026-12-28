package com.monji.loveable.dto.projectinvite;

import jakarta.validation.constraints.NotBlank;

public record AcceptInviteDto(
        @NotBlank
        String token
) {
}
