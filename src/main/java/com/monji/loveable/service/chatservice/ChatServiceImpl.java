package com.monji.loveable.service.chatservice;

import com.monji.loveable.dto.ai.AiChatEvent;
import com.monji.loveable.dto.ai.AiReply;
import com.monji.loveable.dto.chat.MessageResponseDto;
import com.monji.loveable.dto.chat.SessionResponseDto;
import com.monji.loveable.dto.chatevent.SendContext;
import com.monji.loveable.entity.chat.ChatEvent;
import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.entity.chat.ChatSession;
import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.enums.ChatEventType;
import com.monji.loveable.enums.ChatMessageRole;
import com.monji.loveable.error.exceptions.DailyLimitExceedException;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.repository.chat.ChatMessageRepository;
import com.monji.loveable.repository.chat.ChatSessionRepository;
import com.monji.loveable.repository.chatevent.ChatEventRepository;
import com.monji.loveable.service.aiservice.AiService;
import com.monji.loveable.service.filestorageservice.ProjectFileService;
import com.monji.loveable.service.previewservice.PreviewService;
import com.monji.loveable.service.projectservice.ProjectAccessService;
import com.monji.loveable.service.userservice.UserService;
import com.monji.loveable.tools.AiResponseParser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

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
    private final AiResponseParser aiResponseParser;
    private final ProjectFileService projectFileService;
    private final ChatEventRepository chatEventRepository;
    private final PreviewService previewService;

    @Value("${app.chat.daily-limit:20}")
    private int dailyLimit;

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
        return send(sessionId, content, null);
    }

    private AiChatEvent saveIfFile(Long projectId, AiChatEvent event) {
        if(event.type() != ChatEventType.FILE_EDIT) {
            return event;
        }
        try {
            projectFileService.save(projectId, event.filePath(), event.content());
            return event;
        } catch (Exception e) {
            log.error("Could not save {}", event.filePath(), e);
            return new AiChatEvent(ChatEventType.ERROR, event.filePath(), "Could not save " + event.filePath());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponseDto> getMessages(Long sessionId) {
        ChatSession session = requireSession(sessionId);
        projectAccessService.requireMember(session.getProject().getId());
        Map<Long, List<ChatEvent>> events = chatEventRepository.findByChatMessageChatSessionIdOrderBySequenceNoAsc(sessionId).stream()
                .collect(Collectors.groupingBy(e -> e.getChatMessage().getId()));
        return chatMessageRepository.findByChatSessionIdOrderByIdAsc(sessionId)
                .stream().map(message -> MessageResponseDto.from(message, events.getOrDefault(message.getId(), List.of()))).toList();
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

    @Override
    public MessageResponseDto send(Long sessionId, String content, Consumer<String> onToken) {
        SendContext context = transactionTemplate.execute(status -> {
            ChatSession chatSession = requireSession(sessionId);
            Long projectId = chatSession.getProject().getId();
            projectAccessService.requireEditor(chatSession.getProject().getId());

            long usedToday = chatMessageRepository.countByChatSessionUserIdAndRoleAndCreatedAtGreaterThanEqual(chatSession.getUser().getId(),
                    ChatMessageRole.USER,
                    Instant.now().truncatedTo(ChronoUnit.DAYS));

            if(usedToday > dailyLimit) {
                throw new DailyLimitExceedException(dailyLimit);
            }

            chatMessageRepository.saveAndFlush(ChatMessage.builder()
                    .chatSession(chatSession)
                    .content(content)
                    .role(ChatMessageRole.USER)
                    .build());
            chatSession.setUpdatedAt(Instant.now());
            List<ChatMessage> all = chatMessageRepository.findByChatSessionIdOrderByIdAsc(chatSession.getId());
            return new SendContext(projectId, all.subList(Math.max(0, all.size() - 20), all.size()));
        });

        AiReply reply = onToken == null ? aiService.reply(context.projectId(), context.history()) :
                aiService.stream(context.projectId(), context.history(), onToken);

        List<AiChatEvent> events = aiResponseParser.parse(reply.content()).stream()
                .map(event -> saveIfFile(context.projectId(), event))
                .toList();

        if(events.stream().anyMatch(e -> e.type() == ChatEventType.FILE_EDIT)) {
            try {
                previewService.sync(context.projectId());
            } catch (Exception e) {
                log.warn("Could not update preview for project {}", context.projectId(), e);
            }
        }

        return transactionTemplate.execute(status -> {
            ChatMessage message = chatMessageRepository.saveAndFlush(ChatMessage.builder()
                    .chatSession(chatSessionRepository.getReferenceById(sessionId))
                    .role(ChatMessageRole.ASSISTANT)
                    .content(reply.content())
                    .tokensUsed(reply.tokens())
                    .build());

            List<ChatEvent> eventList = new ArrayList<>();

            for(AiChatEvent event : events) {
                eventList.add(ChatEvent.builder()
                        .chatMessage(message)
                        .type(event.type())
                        .sequenceNo(eventList.size() + 1)
                        .filePath(event.filePath())
                        .content(event.type() == ChatEventType.FILE_EDIT ? null : event.content())
                        .build());
            }
            return MessageResponseDto.from(message, chatEventRepository.saveAll(eventList));
        });
    }

    @Override
    public void emit(SseEmitter emitter, String name, Object data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data, MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            log.debug("Client disconnected", e);
        }
    }
}
