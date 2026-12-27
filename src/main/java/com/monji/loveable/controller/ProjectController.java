package com.monji.loveable.controller;

import com.monji.loveable.dto.project.ProjectRequestDto;
import com.monji.loveable.dto.project.ProjectResponseDto;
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
}
