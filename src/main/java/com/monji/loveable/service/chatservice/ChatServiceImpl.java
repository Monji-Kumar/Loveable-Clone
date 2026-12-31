package com.monji.loveable.service.chatservice;

import com.monji.loveable.dto.ai.AiReply;
import com.monji.loveable.dto.chat.MessageResponseDto;
import com.monji.loveable.dto.chat.SessionResponseDto;
import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.entity.chat.ChatSession;
import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.enums.ChatMessageRole;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.chat.ChatMessageRepository;
import com.monji.loveable.repository.chat.ChatSessionRepository;
import com.monji.loveable.service.aiservice.AiService;
import com.monji.loveable.service.projectservice.ProjectAccessService;
import com.monji.loveable.service.userservice.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ProjectAccessService projectAccessService;
    private final UserService userService;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AiService aiService;
    private final TransactionTemplate transactionTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SessionResponseDto createSession(Long projectId, String title) {
        ProjectMember me = projectAccessService.requireEditor(projectId);
        ChatSession chatSession = chatSessionRepository.saveAndFlush(ChatSession.builder()
                        .title(title)
                        .project(me.getProject())
                        .user(me.getUser())
                .build());
        return SessionResponseDto.from(chatSession);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResponseDto> getSessions(Long projectId) {
        projectAccessService.requireMember(projectId);
        Long userId = userService.getCurrentLoggedInUser().getId();
        return chatSessionRepository.findByProjectIdAndUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(projectId, userId)
                .stream().map(SessionResponseDto::from).toList();
    }

    @Override
    public MessageResponseDto send(Long sessionId, String content) {
        List<ChatMessage> history = transactionTemplate.execute(status -> {
            ChatSession chatSession = requireSession(sessionId);
            projectAccessService.requireEditor(chatSession.getProject().getId());
            chatMessageRepository.saveAndFlush(ChatMessage.builder()
                            .chatSession(chatSession)
                            .content(content)
                            .role(ChatMessageRole.USER)
                    .build());
            chatSession.setUpdatedAt(Instant.now());
            List<ChatMessage> all = chatMessageRepository.findByChatSessionIdOrderByIdAsc(chatSession.getId());
            return all.subList(Math.max(0, all.size() - 20), all.size());
        });

        AiReply reply = aiService.reply(history);

        return transactionTemplate.execute(status -> MessageResponseDto.from(
            chatMessageRepository.saveAndFlush(ChatMessage.builder()
                            .chatSession(chatSessionRepository.getReferenceById(sessionId))
                            .role(ChatMessageRole.ASSISTANT)
                            .content(reply.content())
                            .tokensUsed(reply.tokens())
                    .build())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponseDto> getMessages(Long sessionId) {
        ChatSession session = requireSession(sessionId);
        projectAccessService.requireMember(session.getProject().getId());
        return chatMessageRepository.findByChatSessionIdOrderByIdAsc(sessionId)
                .stream().map(MessageResponseDto::from).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId) {
        ChatSession session = requireSession(sessionId);
        projectAccessService.requireMember(session.getProject().getId());
        session.setDeletedAt(Instant.now());
        chatSessionRepository.saveAndFlush(session);
    }

    private ChatSession requireSession(Long sessionId) {
        Long userId = userService.getCurrentLoggedInUser().getId();
        return chatSessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat session", sessionId.toString()));
    }
}
