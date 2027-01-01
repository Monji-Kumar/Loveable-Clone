package com.monji.loveable.controller;

import com.monji.loveable.dto.projectfile.FileSaveRequestDto;
import com.monji.loveable.entity.project.ProjectFile;
import com.monji.loveable.service.filestorageservice.ProjectFileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value = "/api/files")
@RequiredArgsConstructor
@Slf4j
public class ProjectFileController {

    private final ProjectFileService projectFileService;

    @PostMapping(value = "save")
    public ResponseEntity<?> save(@RequestParam Long projectId, @RequestParam String path, @Valid @RequestBody FileSaveRequestDto fileSaveRequestDto) {
        return ResponseEntity.ok().body(projectFileService.save(projectId, path, fileSaveRequestDto.content()));
    }

    @GetMapping(value = "content")
    public ResponseEntity<?> content(@RequestParam Long projectId, @RequestParam String path) {
        return ResponseEntity.ok().body(projectFileService.read(projectId, path));
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam Long projectId) {
        return ResponseEntity.ok().body(projectFileService.list(projectId));
    }

    @DeleteMapping
    public ResponseEntity<?> delete(@RequestParam Long projectId, @RequestParam String path) {
        projectFileService.delete(projectId, path);
        return ResponseEntity.ok().body("File deleted successfully");
    }

    @GetMapping(value = "download")
    public ResponseEntity<?> download(@RequestParam Long projectId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=project-" + projectId + ".zip")
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(projectFileService.zip(projectId));
    }
}
