package com.monji.loveable.tools;

import com.monji.loveable.service.filestorageservice.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class FileReadTool {

    private final ProjectFileService projectFileService;
    private final Long projectId;
    private final SecurityContext securityContext = SecurityContextHolder.getContext();

    @Tool(name = "read_files", description = "Read the contents of files in the current project")
    private String readFiles(List<String> paths) {
        SecurityContext previous = SecurityContextHolder.getContext();
        SecurityContextHolder.setContext(securityContext);
        try {
            return doRead(paths);
        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }

    private String doRead(List<String> paths) {
        StringBuilder result = new StringBuilder();
        for(String path : paths.stream().limit(10).toList()) {
            result.append("---").append(path).append("---\n");
            try {
                result.append(projectFileService.read(projectId, path).content());
            } catch (Exception e) {
                log.warn("Could not read project file {}", path, e);
                result.append("File not found");
            }
            result.append("\n");
        }
        return result.toString();
    }
}
