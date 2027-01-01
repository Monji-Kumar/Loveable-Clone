package com.monji.loveable.controller;

import com.monji.loveable.dto.chat.MessageRequestDto;
import com.monji.loveable.dto.chat.SessionRequestDto;
import com.monji.loveable.error.exceptions.DailyLimitExceedException;
import com.monji.loveable.service.chatservice.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@RestController
@RequestMapping(value = "/api/chat")
@Slf4j
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    private final Executor streamExecutor = new DelegatingSecurityContextExecutor(Executors.newVirtualThreadPerTaskExecutor());

    @PostMapping(value = "create-session")
    public ResponseEntity<?> createSession(@RequestParam Long projectId, @Valid @RequestBody SessionRequestDto sessionRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chatService.createSession(projectId, sessionRequestDto.title()));
    }

    @GetMapping(value = "sessions")
    public ResponseEntity<?> getSessions(@RequestParam Long projectId) {
        return ResponseEntity.ok().body(chatService.getSessions(projectId));
    }

    @PostMapping(value = "send-message")
    public ResponseEntity<?> sendMessage(@RequestParam Long sessionId, @Valid @RequestBody MessageRequestDto messageRequestDto) {
        return ResponseEntity.ok().body(chatService.send(sessionId, messageRequestDto.content()));
    }

    @GetMapping(value = "get-messages")
    public ResponseEntity<?> getMessages(@RequestParam Long sessionId) {
        return ResponseEntity.ok().body(chatService.getMessages(sessionId));
    }

    @DeleteMapping(value = "delete-session")
    public ResponseEntity<?> deleteSession(@RequestParam Long sessionId) {
        chatService.deleteSession(sessionId);
        return ResponseEntity.ok().body("Session deleted successfully");
    }

    @PostMapping(value = "stream-message", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamMessage(@RequestParam Long sessionId, @Valid @RequestBody MessageRequestDto messageRequestDto) {
        SseEmitter emitter = new SseEmitter(360_000L);

        streamExecutor.execute(() -> {
            try {
                var message = chatService.send(sessionId, messageRequestDto.content(),
                        token -> chatService.emit(emitter, "token", Map.of("text", token)));
                chatService.emit(emitter, "done", message);
            } catch (DailyLimitExceedException e) {
                chatService.emit(emitter, "error", Map.of("message", e.getMessage()));
            } catch (Exception e) {
                log.error("Streaming failed", e);
                chatService.emit(emitter, "error", Map.of("message", "Could not generate a reply"));
            } finally {
                emitter.complete();
            }
        });

        return emitter;
    }
}
