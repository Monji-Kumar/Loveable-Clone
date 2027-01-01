package com.monji.loveable.controller;

import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
import com.monji.loveable.dto.projectinvite.AcceptInviteDto;
import com.monji.loveable.dto.projectinvite.InviteRequestDto;
import com.monji.loveable.enums.ProjectRole;
import com.monji.loveable.service.projectservice.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping(value = "create")
    public ResponseEntity<?> create(@Valid @RequestBody ProjectRequestDto projectRequestDto) {
        ProjectResponseDto projectResponse = projectService.createProject(projectRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectResponse);
    }

    @GetMapping
    public ResponseEntity<?> getAllProjects() {
        List<ProjectResponseDto> projects =  projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    @GetMapping(value = "get-project")
    public ResponseEntity<?> getProjectById(@RequestParam Long id) {
        ProjectResponseDto projectResponse = projectService.getProjectById(id);
        return ResponseEntity.ok(projectResponse);
    }

    @PutMapping(value = "update-project")
    public ResponseEntity<?> updateProject(@RequestParam Long id, @Valid @RequestBody ProjectRequestDto projectRequestDto) {
        ProjectResponseDto projectResponse = projectService.updateProject(id, projectRequestDto);
        return ResponseEntity.ok(projectResponse);
    }

    @DeleteMapping(value = "delete-project")
    public ResponseEntity<?> deleteProject(@RequestParam Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "invite-member")
    public ResponseEntity<?> invite(@RequestParam Long projectId, @Valid @RequestBody InviteRequestDto inviteRequestDto) {
        projectService.inviteMember(projectId, inviteRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Invite Sent successfully");
    }

    @PostMapping(value = "accept-invite")
    public ResponseEntity<?> acceptInvite(@Valid @RequestBody AcceptInviteDto acceptInviteDto) {
        projectService.acceptInvite(acceptInviteDto.token());
        return ResponseEntity.ok().body("Invite accepted Successfully");
    }

    @PostMapping(value = "preview-invite")
    public ResponseEntity<?> previewInvite(@Valid @RequestBody AcceptInviteDto acceptInviteDto) {
        return ResponseEntity.ok().body(projectService.previewInvite(acceptInviteDto.token()));
    }

    @PostMapping(value = "decline-invite")
    public ResponseEntity<?> declineInvite(@Valid @RequestBody AcceptInviteDto acceptInviteDto) {
        projectService.declineInvite(acceptInviteDto.token());
        return ResponseEntity.ok().body("Invite declined Successfully");
    }

    @GetMapping(value = "members")
    public ResponseEntity<?> getMembers(@RequestParam Long projectId) {
        return ResponseEntity.ok(projectService.getMembers(projectId));
    }

    @PutMapping("update-role")
    public ResponseEntity<?> updateRole(@RequestParam Long projectId, @RequestParam Long userId, @RequestParam ProjectRole projectRole) {
        projectService.updateRole(projectId, userId, projectRole);
        return ResponseEntity.ok().body("Role updated successfully");
    }

    @DeleteMapping("remove-member")
    public ResponseEntity<?> removeMember(@RequestParam Long projectId, @RequestParam Long userId) {
        projectService.removeMember(projectId, userId);
        return ResponseEntity.ok().body("Member removed successfully");
    }
}
