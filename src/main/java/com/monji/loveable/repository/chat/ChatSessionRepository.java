package com.monji.loveable.repository.chat;

import com.monji.loveable.entity.chat.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findByProjectIdAndUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(Long projectId, Long userId);

    Optional<ChatSession> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
}
