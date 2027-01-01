package com.monji.loveable.service.filestorageservice;

import com.monji.loveable.dto.projectfile.FileContentDto;
import com.monji.loveable.dto.projectfile.FileResponseDto;

import java.util.List;

public interface ProjectFileService {
    FileResponseDto save(Long projectId, String path, String content);
    List<FileResponseDto> list(Long projectId);
    FileContentDto read(Long projectId, String path);
    void delete(Long projectId, String path);
    byte[] zip(long projectId);
}
