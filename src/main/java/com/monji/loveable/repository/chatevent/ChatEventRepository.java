package com.monji.loveable.repository.chatevent;

import com.monji.loveable.entity.chat.ChatEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatEventRepository extends JpaRepository<ChatEvent, Long> {
    List<ChatEvent> findByChatMessageChatSessionIdOrderBySequenceNoAsc(Long sessionId);
}
