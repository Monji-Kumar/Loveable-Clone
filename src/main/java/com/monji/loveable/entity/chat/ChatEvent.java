package com.monji.loveable.entity.chat;

import com.monji.loveable.enums.ChatEventType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "chat_event",
        uniqueConstraints = @UniqueConstraint(name = "uk_chat_event_message_seq",columnNames = {"chat_message_id", "sequence_no"}))
public class ChatEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "chat_event_seq_gen")
    @SequenceGenerator(name = "chat_event_seq_gen", sequenceName = "chat_event_seq", allocationSize = 1, initialValue = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chat_message_id", nullable = false)
    private ChatMessage chatMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "chat_event_type", nullable = false)
    @Builder.Default
    private ChatEventType type = ChatEventType.TEXT;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String filePath;

    @CreationTimestamp
    private Instant createdAt;
}
