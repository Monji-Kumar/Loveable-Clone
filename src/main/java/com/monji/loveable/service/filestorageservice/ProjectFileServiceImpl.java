package com.monji.loveable.service.filestorageservice;

import com.monji.loveable.dto.projectfile.FileContentDto;
import com.monji.loveable.dto.projectfile.FileResponseDto;
import com.monji.loveable.entity.project.ProjectFile;
import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.projectfile.ProjectFileRepository;
import com.monji.loveable.service.projectservice.ProjectAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private static final String CONTENT_TYPE = "text/plain; charset=utf-8";

    private final ProjectAccessService projectAccessService;
    private final ProjectFileRepository projectFileRepository;
    private final FileStorageService fileStorageService;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public FileResponseDto save(Long projectId, String path, String content) {
        ProjectMember me = projectAccessService.requireEditor(projectId);
        String key = fileStorageService.buildKey(projectId, path);
        byte[] bytes = content.getBytes();

        ProjectFile file = projectFileRepository.findByProjectIdAndFilePath(projectId, path)
                .orElseGet(() -> ProjectFile.builder()
                        .project(me.getProject())
                        .filePath(path)
                        .s3Key(key)
                        .build());
        file.setSizeBytes((long) bytes.length);
        file.setContentType(CONTENT_TYPE);
        file.setContentHash(sha256(bytes));
        file.setUpdatedBy(me.getUser());

        ProjectFile savedFile = projectFileRepository.saveAndFlush(file);
        fileStorageService.save(key, bytes, CONTENT_TYPE);
        return FileResponseDto.from(savedFile);
    }

    @Transactional(readOnly = true)
    @Override
    public List<FileResponseDto> list(Long projectId) {
        projectAccessService.requireMember(projectId);
        return projectFileRepository.findByProjectIdOrderByFilePath(projectId).stream()
                .map(FileResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public FileContentDto read(Long projectId, String path) {
        projectAccessService.requireMember(projectId);
        ProjectFile file = requireFile(projectId, path);
        return new FileContentDto(path, new String(fileStorageService.read(file.getS3Key()), StandardCharsets.UTF_8));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long projectId, String path) {
        projectAccessService.requireEditor(projectId);
        ProjectFile file = requireFile(projectId, path);
        projectFileRepository.delete(file);
        fileStorageService.delete(file.getS3Key());
    }

    @Override
    public byte[] zip(long projectId) {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            for (var file : list(projectId)) {
                zip.putNextEntry(new ZipEntry(file.path()));
                zip.write(read(projectId, file.path()).content().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }

    private ProjectFile requireFile(Long projectId, String path) {
        return projectFileRepository.findByProjectIdAndFilePath(projectId, path)
                .orElseThrow(() -> new ResourceNotFoundException("File", path));
    }

    private String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
