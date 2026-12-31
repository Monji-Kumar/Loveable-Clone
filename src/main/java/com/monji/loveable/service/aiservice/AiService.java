package com.monji.loveable.service.aiservice;

import com.monji.loveable.dto.ai.AiReply;
import com.monji.loveable.entity.chat.ChatMessage;

import java.util.List;

public interface AiService {
    public AiReply reply(Long projectId, List<ChatMessage> history);
}
