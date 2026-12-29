package com.monji.loveable.repository.projectfile;

import com.monji.loveable.entity.project.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectFileRepository extends JpaRepository<ProjectFile, Long> {
    Optional<ProjectFile> findByProjectIdAndFilePath(Long projectId, String filePath);
    List<ProjectFile> findByProjectIdOrderByFilePath(Long projectId);
}
