package com.monji.loveable.entity.chat;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "chat_message")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "chat_msg_seq_gen")
    @SequenceGenerator(name = "chat_msg_seq_gen", sequenceName = "chat_msg_seq", allocationSize = 1, initialValue = 1)
    private Long id;

    //TODO: Chat session entity mapping
    //TODO: message role planning
    //TODO: List of Chat events

    @Column(columnDefinition = "TEXT")
    private String content;

    Integer tokensUsed = 0;

    @CreationTimestamp
    private Date createTime;
}
