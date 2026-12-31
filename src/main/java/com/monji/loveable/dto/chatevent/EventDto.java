package com.monji.loveable.dto.chatevent;

import com.monji.loveable.entity.chat.ChatEvent;
import com.monji.loveable.enums.ChatEventType;

public record EventDto(
        ChatEventType type,
        Integer sequenceNo,
        String filePath,
        String content
) {
    public static EventDto from(ChatEvent event) {
        return new EventDto(event.getType(), event.getSequenceNo(), event.getFilePath(), event.getContent());
    }
}
