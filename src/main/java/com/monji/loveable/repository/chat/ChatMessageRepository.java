package com.monji.loveable.repository.chat;

import com.monji.loveable.entity.chat.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByChatSessionIdOrderByIdAsc(Long chatSessionId);
}
