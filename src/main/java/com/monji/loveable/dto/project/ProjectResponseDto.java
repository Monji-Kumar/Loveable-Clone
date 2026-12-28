package com.monji.loveable.dto.project;

import com.monji.loveable.entity.project.Project;

import java.time.Instant;

public record ProjectResponseDto(
        Long id,
        String name,
        String description,
        OwnerDto owner,
        String templateKey,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt,
        Long version
) {
    public static ProjectResponseDto from(Project project) {
        return new ProjectResponseDto(project.getId(), project.getName(), project.getDescription(), OwnerDto.from(project.getOwner()), project.getTemplateKey(),
                project.getCreatedAt(), project.getUpdatedAt(), project.getDeletedAt(), project.getVersion());
    }
}
