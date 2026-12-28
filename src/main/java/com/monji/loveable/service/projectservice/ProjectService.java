package com.monji.loveable.service.projectservice;

import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
import com.monji.loveable.dto.projectinvite.InvitePreviewDto;
import com.monji.loveable.dto.projectinvite.InviteRequestDto;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProjectService {
    public List<ProjectResponseDto> getAllProjects();

    ProjectResponseDto createProject(@Valid ProjectRequestDto projectRequestDto);

    ProjectResponseDto getProjectById(Long id);

    ProjectResponseDto updateProject(Long id, ProjectRequestDto dto);

    void deleteProject(Long id);

    @Transactional(rollbackFor = Exception.class)
    String inviteMember(Long projectId, InviteRequestDto dto);

    @Transactional(rollbackFor = Exception.class)
    void acceptInvite(String token);

    @Transactional(readOnly = true)
    InvitePreviewDto previewInvite(String token);

    @Transactional(rollbackFor = Exception.class)
    void declineInvite(String token);
}
