package com.monji.loveable.repository.projectinvite;

import com.monji.loveable.entity.project.ProjectInvite;
import com.monji.loveable.enums.ProjectInviteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectInviteRepository extends JpaRepository<ProjectInvite, Long> {
    Optional<ProjectInvite> findByTokenHash(String tokenHash);
    Optional<ProjectInvite> findByProjectIdAndEmailAndStatus(Long projectId, String email, ProjectInviteStatus status);
}
