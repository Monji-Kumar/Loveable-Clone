package com.monji.loveable.service.aiservice;

import com.monji.loveable.dto.ai.AiReply;
import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.enums.ChatMessageRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private static final String SYSTEM_PROMPT =
            "You are a coding assistant that helps users build web applications. Be concise.";

    private final ChatClient chatClient;
    @Override
    public AiReply reply(List<ChatMessage> history) {
        List<Message> messages = history.stream().map(m ->
                m.getRole() == ChatMessageRole.USER ? (Message) new UserMessage(m.getContent())
                : new AssistantMessage(m.getContent())).toList();

        ChatResponse chatResponse = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(messages)
                .call().chatResponse();

        Integer tokens = chatResponse.getMetadata().getUsage().getTotalTokens();
        return new AiReply(chatResponse.getResult().getOutput().getText(), tokens == null ? 0 : tokens);
    }
}
