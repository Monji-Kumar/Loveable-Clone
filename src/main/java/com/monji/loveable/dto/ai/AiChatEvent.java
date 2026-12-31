package com.monji.loveable.dto.ai;

import com.monji.loveable.enums.ChatEventType;

public record AiChatEvent(
        ChatEventType type,
        String filePath,
        String content
) {
}
