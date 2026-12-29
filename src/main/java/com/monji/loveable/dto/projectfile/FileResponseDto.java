package com.monji.loveable.dto.projectfile;

import com.monji.loveable.entity.project.ProjectFile;

import java.time.Instant;

public record FileResponseDto(
        String path,
        Long sizeBytes,
        Instant updatedAt
) {
    public static FileResponseDto from(ProjectFile projectFile) {
        return new FileResponseDto(projectFile.getFilePath(), projectFile.getSizeBytes(), projectFile.getUpdatedAt());
    }
}
