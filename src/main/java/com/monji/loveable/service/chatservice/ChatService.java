package com.monji.loveable.service.chatservice;

import com.monji.loveable.dto.chat.MessageResponseDto;
import com.monji.loveable.dto.chat.SessionResponseDto;

import java.util.List;

public interface ChatService {
    SessionResponseDto createSession(Long projectId, String title);
    List<SessionResponseDto> getSessions(Long projectId);
    MessageResponseDto send(Long sessionId, String content);
    List<MessageResponseDto> getMessages(Long sessionId);
    void deleteSession(Long sessionId);
}
