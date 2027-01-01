package com.monji.loveable.controller;

import com.monji.loveable.service.previewservice.PreviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/preview")
@RequiredArgsConstructor
public class PreviewController {

    private final PreviewService previewService;

    @PostMapping(value = "start")
    public ResponseEntity<?> start(@RequestParam Long projectId) {
        return ResponseEntity.ok(Map.of("url", previewService.start(projectId)));
    }

    @PostMapping(value = "refresh")
    public ResponseEntity<?> refresh(@RequestParam Long projectId) {
        return ResponseEntity.ok(Map.of("url", previewService.refresh(projectId)));
    }

    @PostMapping(value = "stop")
    public ResponseEntity<?> stop(@RequestParam Long projectId) {
        previewService.stop(projectId);
        return ResponseEntity.ok().body("Preview stopped");
    }
}
