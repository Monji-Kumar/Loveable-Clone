package com.monji.loveable.service.projectservice;

import com.monji.loveable.dto.event.InviteCreateEvent;
import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
import com.monji.loveable.dto.projectinvite.InvitePreviewDto;
import com.monji.loveable.dto.projectinvite.InviteRequestDto;
import com.monji.loveable.dto.projectmember.MemberResponseDto;
import com.monji.loveable.entity.project.Project;
import com.monji.loveable.entity.project.ProjectInvite;
import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.enums.ProjectInviteStatus;
import com.monji.loveable.enums.ProjectRole;
import com.monji.loveable.error.exceptions.BadRequestException;
import com.monji.loveable.error.exceptions.ResourceAlreadyExistsException;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.project.ProjectRepository;
import com.monji.loveable.repository.projectinvite.ProjectInviteRepository;
import com.monji.loveable.repository.projectmember.ProjectMemberRepository;
import com.monji.loveable.service.filestorageservice.ProjectFileService;
import com.monji.loveable.service.refreshtoken.RefreshTokenService;
import com.monji.loveable.service.userservice.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final UserService userService;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectInviteRepository projectInviteRepository;
    private final RefreshTokenService refreshTokenService;
    private final ApplicationEventPublisher eventPublisher;
    private final ProjectFileService projectFileService;

    private static final List<String> STARTER_FILES = List.of("package.json", "index.html", "vite.config.ts",
            "tsconfig.json", "src/main.tsx", "src/App.tsx", "src/index.css");

    private void addStartedFiles(long projectId) {
        for(String path : STARTER_FILES) {
            try (var in = new ClassPathResource("starter-template/" + path).getInputStream()) {
                projectFileService.save(projectId, path, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new UncheckedIOException("Could not load starter file ", e);
            }
        }
    }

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

        addStartedFiles(project.getId());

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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String inviteMember(Long projectId, InviteRequestDto dto) {
        ProjectMember me = requireMember(projectId);
        if(me.getRole() != ProjectRole.OWNER) {
            throw new AccessDeniedException("Only Owners can invite a project");
        }
        if(dto.role() == ProjectRole.OWNER){
            throw new AccessDeniedException("Cannot invite another owner in the project");
        }

        String email = dto.email().toLowerCase();

        User invitee = userService.findByEmail(email);
        if(invitee != null && projectMemberRepository.findByProjectIdAndUserId(projectId, invitee.getId()).isPresent()) {
            throw new ResourceAlreadyExistsException("Already a member");
        }

        projectInviteRepository.findByProjectIdAndEmailAndStatus(projectId, email, ProjectInviteStatus.PENDING)
                .ifPresent(oldInvite -> {
                    if(oldInvite.getExpiresAt().isAfter(Instant.now())){
                        throw new ResourceAlreadyExistsException("Invite Already pending");
                    }
                    oldInvite.setStatus(ProjectInviteStatus.EXPIRED);
                    projectInviteRepository.saveAndFlush(oldInvite);
                });

        String token = UUID.randomUUID().toString();
        projectInviteRepository.save(ProjectInvite.builder()
                        .project(me.getProject())
                        .email(email)
                        .role(dto.role())
                        .invitedBy(me.getUser())
                        .tokenHash(refreshTokenService.hash(token))
                        .expiresAt(Instant.now().plus(Duration.ofDays(7)))
                .build());

        eventPublisher.publishEvent(new InviteCreateEvent(email, me.getProject().getName(), me.getUser().getName(), token));
        return token;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void acceptInvite(String token) {
        User user = userService.getCurrentLoggedInUser();
        ProjectInvite invite = requireInvite(token, user);

        projectMemberRepository.save(ProjectMember.builder()
                        .user(user)
                        .project(invite.getProject())
                        .invitedBy(invite.getInvitedBy())
                        .role(invite.getRole())
                        .joinedAt(Instant.now())
                .build());

        invite.setStatus(ProjectInviteStatus.ACCEPTED);
        invite.setAcceptedAt(Instant.now());
        projectInviteRepository.save(invite);
    }

    private ProjectInvite requireInvite(String token, User user) {
        return projectInviteRepository.findByTokenHash(refreshTokenService.hash(token))
                .filter(i -> i.getStatus() == ProjectInviteStatus.PENDING)
                .filter(i -> i.getExpiresAt().isAfter(Instant.now()))
                .filter(i -> i.getProject().getDeletedAt() == null)
                .filter(i -> i.getEmail().equalsIgnoreCase(user.getEmail()))
                .orElseThrow(() -> new BadRequestException("Invalid or expired invite"));
    }

    @Transactional(readOnly = true)
    @Override
    public InvitePreviewDto previewInvite(String token) {
        ProjectInvite invite = requireInvite(token, userService.getCurrentLoggedInUser());
        return new InvitePreviewDto(invite.getProject().getName(), invite.getInvitedBy().getName(), invite.getRole(), invite.getExpiresAt());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void declineInvite(String token) {
        ProjectInvite invite =  requireInvite(token, userService.getCurrentLoggedInUser());
        invite.setStatus(ProjectInviteStatus.DECLINED);
        invite.setExpiresAt(Instant.now());
        projectInviteRepository.save(invite);
    }

    @Transactional(readOnly = true)
    @Override
    public List<MemberResponseDto> getMembers(Long projectId) {
        requireMember(projectId);
        return projectMemberRepository.findByProjectId(projectId).stream()
                .map(MemberResponseDto::from)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRole(Long projectId, Long userId, ProjectRole role) {
        if(requireMember(projectId).getRole() != ProjectRole.OWNER){
            throw new AccessDeniedException("Only Owners can change role");
        }
        ProjectMember target = findMember(projectId, userId);
        if(target.getRole() == ProjectRole.OWNER || role == ProjectRole.OWNER){
            throw new AccessDeniedException("Project Ownership cannot change here");
        }
        target.setRole(role);
        projectMemberRepository.save(target);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeMember(Long projectId, Long userId) {
        ProjectMember me = requireMember(projectId);
        boolean leaving = me.getUser().getId().equals(userId);
        if(!leaving && me.getRole() != ProjectRole.OWNER){
            throw new AccessDeniedException("Only Owners can remove members");
        }

        ProjectMember target = findMember(projectId, userId);
        if(target.getRole() == ProjectRole.OWNER){
            throw new AccessDeniedException("The owner cannot be removed");
        }

        projectMemberRepository.delete(target);
    }

    private ProjectMember findMember(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", userId.toString()));
    }
}
