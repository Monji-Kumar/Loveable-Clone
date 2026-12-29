package com.monji.loveable.service.projectservice;

import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.enums.ProjectRole;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.projectmember.ProjectMemberRepository;
import com.monji.loveable.service.userservice.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectAccessServiceImpl implements ProjectAccessService {

    private final UserService userService;
    private final ProjectMemberRepository projectMemberRepository;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ProjectMember requireMember(Long projectId) {
        Long userId = userService.getCurrentLoggedInUser().getId();
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .filter(m -> m.getProject().getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ProjectMember requireEditor(Long projectId) {
        ProjectMember projectMember = requireMember(projectId);
        if(projectMember.getRole() == ProjectRole.VIEWER) {
            throw new AccessDeniedException("Viewers cannot change files");
        }

        return projectMember;
    }
}
