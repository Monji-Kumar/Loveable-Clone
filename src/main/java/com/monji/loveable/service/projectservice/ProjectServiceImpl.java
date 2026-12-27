package com.monji.loveable.service.projectservice;

import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
import com.monji.loveable.entity.project.Project;
import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.enums.ProjectRole;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.project.ProjectRepository;
import com.monji.loveable.repository.projectmember.ProjectMemberRepository;
import com.monji.loveable.service.userservice.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final UserService userService;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getAllProjects() {
        User user = userService.getCurrentLoggedInUser();
        if(user==null){
            throw new RuntimeException("Invalid user");
        }

        List<Project> projects = projectRepository.findAllAccessible(user.getId());
        return projects.stream().map(ProjectResponseDto::from).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectResponseDto createProject(ProjectRequestDto projectRequestDto) {
        User user = userService.getCurrentLoggedInUser();
        if(user==null){
            throw new RuntimeException("Invalid user");
        }

        Project project = projectRepository.save(Project.builder()
                        .name(projectRequestDto.name())
                        .description(projectRequestDto.description())
                        .owner(user)
                .build());

        projectMemberRepository.save(ProjectMember.builder()
                        .project(project)
                        .user(user)
                        .role(ProjectRole.OWNER)
                .build());

        return ProjectResponseDto.from(project);
    }

    private ProjectMember requireMember(Long projectId) {
        Long userId = userService.getCurrentLoggedInUser().getId();
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .filter( m-> m.getProject().getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
    }

    @Transactional(readOnly = true)
    @Override
    public ProjectResponseDto getProjectById(Long id) {
        return ProjectResponseDto.from(requireMember(id).getProject());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ProjectResponseDto updateProject(Long id, ProjectRequestDto dto) {
        ProjectMember member = requireMember(id);
        if(member.getRole()==ProjectRole.VIEWER){
            throw new AccessDeniedException("Viewers cannot perform edit");
        }
        Project project = member.getProject();
        project.setName(dto.name());
        project.setDescription(dto.description());
        return ProjectResponseDto.from(projectRepository.saveAndFlush(project));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteProject(Long id) {
        ProjectMember member = requireMember(id);
        if(member.getRole() != ProjectRole.OWNER){
            throw new AccessDeniedException("Only Owners can delete a project");
        }

        member.getProject().setDeletedAt(Instant.now());
    }
}
