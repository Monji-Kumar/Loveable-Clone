package com.monji.loveable.dto.projectinvite;

import com.monji.loveable.enums.ProjectRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteRequestDto (
        @NotBlank
        @Email
        String email,
        @NotNull
        ProjectRole role
){
}
