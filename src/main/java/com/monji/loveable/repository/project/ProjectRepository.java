package com.monji.loveable.repository.project;

import com.monji.loveable.entity.project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("""
        SELECT m.project FROM ProjectMember m
        WHERE m.user.id = :userId AND
        m.project.deletedAt IS NULL
        """)
    List<Project> findAllAccessible(Long userId);
}
