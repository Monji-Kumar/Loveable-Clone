package com.monji.loveable.tools;

import com.monji.loveable.service.filestorageservice.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class FileReadTool {

    private final ProjectFileService projectFileService;
    private final Long projectId;

    @Tool(name = "read_files", description = "Read the contents of files in the current project")
    public String readFiles(List<String> paths) {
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
