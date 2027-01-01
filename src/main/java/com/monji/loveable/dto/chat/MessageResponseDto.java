package com.monji.loveable.dto.chat;

import com.monji.loveable.dto.chatevent.EventDto;
import com.monji.loveable.entity.chat.ChatEvent;
import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.enums.ChatMessageRole;

import java.time.Instant;
import java.util.List;

public record MessageResponseDto(
        Long id,
        ChatMessageRole role,
        String content,
        Instant createdAt,
        List<EventDto> events
) {
    public static MessageResponseDto from(ChatMessage chatMessage, List<ChatEvent> events) {
        return new MessageResponseDto(chatMessage.getId(), chatMessage.getRole(), chatMessage.getContent(), chatMessage.getCreatedAt(),
                events.stream().map(EventDto::from).toList());
    }
}
