package com.monji.loveable.dto.chat;

import com.monji.loveable.entity.chat.ChatSession;

import java.time.Instant;

public record SessionResponseDto(
        Long id,
        String title,
        Instant createdAt,
        Instant updatedAt
) {
    public static SessionResponseDto from(ChatSession chatSession) {
        return new SessionResponseDto(chatSession.getId(), chatSession.getTitle(), chatSession.getCreatedAt(), chatSession.getUpdatedAt());
    }
}
