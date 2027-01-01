package com.monji.loveable.dto.chatevent;

import com.monji.loveable.entity.chat.ChatMessage;

import java.util.List;

public record SendContext(
        Long projectId,
        List<ChatMessage> history
) {
}
