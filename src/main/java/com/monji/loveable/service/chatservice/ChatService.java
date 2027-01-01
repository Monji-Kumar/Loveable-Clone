package com.monji.loveable.service.chatservice;

import com.monji.loveable.dto.chat.MessageRequestDto;
import com.monji.loveable.dto.chat.MessageResponseDto;
import com.monji.loveable.dto.chat.SessionResponseDto;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.function.Consumer;

public interface ChatService {
    SessionResponseDto createSession(Long projectId, String title);
    List<SessionResponseDto> getSessions(Long projectId);
    MessageResponseDto send(Long sessionId, String content);
    List<MessageResponseDto> getMessages(Long sessionId);
    void deleteSession(Long sessionId);
    MessageResponseDto send(Long sessionId, String content, Consumer<String> onToken);

    void emit(SseEmitter emitter, String name, Object data);
}
