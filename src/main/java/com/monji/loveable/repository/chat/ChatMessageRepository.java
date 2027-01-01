package com.monji.loveable.repository.chat;

import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.enums.ChatMessageRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Date;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByChatSessionIdOrderByIdAsc(Long chatSessionId);

    long countByChatSessionUserIdAndRoleAndCreatedAtGreaterThanEqual(Long userId, ChatMessageRole role, Instant since );
}
