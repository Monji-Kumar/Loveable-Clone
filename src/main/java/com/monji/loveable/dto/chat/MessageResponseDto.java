package com.monji.loveable.dto.chat;

import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.enums.ChatMessageRole;

import java.time.Instant;

public record MessageResponseDto(
        Long id,
        ChatMessageRole role,
        String content,
        Instant createdAt
) {
    public static MessageResponseDto from(ChatMessage chatMessage) {
        return new MessageResponseDto(chatMessage.getId(), chatMessage.getRole(), chatMessage.getContent(), chatMessage.getCreatedAt());
    }
}
