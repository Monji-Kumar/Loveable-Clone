package com.monji.loveable.service.projectservice;

import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
import jakarta.validation.Valid;

import java.util.List;

public interface ProjectService {
    public List<ProjectResponseDto> getAllProjects();

    ProjectResponseDto createProject(@Valid ProjectRequestDto projectRequestDto);

    ProjectResponseDto getProjectById(Long id);

    ProjectResponseDto updateProject(Long id, ProjectRequestDto dto);

    void deleteProject(Long id);
}
