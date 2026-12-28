package com.monji.loveable.dto.projectinvite;

import com.monji.loveable.enums.ProjectRole;

import java.time.Instant;

public record InvitePreviewDto(
        String projectName,
        String inviterName,
        ProjectRole role,
        Instant expiresAt
) {
}
