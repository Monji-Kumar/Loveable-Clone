package com.monji.loveable.service.previewservice;

import com.monji.loveable.service.filestorageservice.ProjectFileService;
import com.monji.loveable.service.projectservice.ProjectAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PreviewServiceImpl implements PreviewService {

    private static final String CONTAINER = "loveable-preview";
    private static final String URL = "http://localhost:5180";

    private final ProjectAccessService projectAccessService;
    private final ProjectFileService projectFileService;

    @Override
    public synchronized String start(Long projectId) {
        projectAccessService.requireEditor(projectId);
        docker(false, "rm", "-f", "-v", CONTAINER);
        try {
            FileSystemUtils.deleteRecursively(dir(projectId));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        copyFiles(projectId);

        docker(true, "run", "-d", "--name", CONTAINER,
                "--memory", "1g", "--cpus", "1",
                "-p", "127.0.0.1:5180:5173",
                "-e", "CHOKIDAR_USEPOLLING=true",
                "--mount", "type=bind,source=" + dir(projectId) + ",target=/app",
                "-v", "loveable-npm-cache:/root/.npm",
                "-v", "/app/node_modules",
                "-w", "/app",
                "node:22-alpine",
                "sh", "-c", "npm install && npx vite --host 0.0.0.0 --port 5173");

        waitUntilReady();
        return URL;
    }

    @Override
    public synchronized String refresh(Long projectId) {
        projectAccessService.requireEditor(projectId);
        copyFiles(projectId);
        waitUntilReady();
        return URL;
    }

    @Override
    public synchronized void stop(Long projectId) {
        projectAccessService.requireEditor(projectId);
        docker(false, "rm", "-f", "-v", CONTAINER);
    }

    @Override
    public void sync(Long projectId) {
        if(Files.isDirectory(dir(projectId))) {
            copyFiles(projectId);
        }
    }

    private Path dir(Long projectId) {
        return Path.of(System.getProperty("java.io.tmpdir"), "loveable-preview", projectId.toString())
                .toAbsolutePath().normalize();
    }

    private void copyFiles(Long projectId) {
        Path root = dir(projectId);
        try {
            Files.createDirectories(root);
            for(var file : projectFileService.list(projectId)) {
                Path target = root.resolve(file.path()).normalize();
                if (!target.startsWith(root)) {
                    continue;
                }
                Files.createDirectories(target.getParent());
                Files.writeString(target, projectFileService.read(projectId, file.path()).content());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void docker(boolean failOnError, String... args) {
        List<String> command = new ArrayList<>(List.of("docker"));
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes());
            if(process.waitFor() != 0 && failOnError) {
                throw new IllegalStateException("Docker failed : " + output);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private void waitUntilReady() {
        var request = HttpRequest.newBuilder(URI.create(URL))
                .timeout(Duration.ofSeconds(5))
                .build();

        try(var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
            for(int attempt = 0; attempt < 90; attempt++) {
                try {
                    if(client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200) {
                        return;
                    }
                } catch (IOException e) {
                    log.debug("Preview is not ready");
                }
                Thread.sleep(2000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("Preview did not start. Check: docker logs loveable-preview");
    }
}
