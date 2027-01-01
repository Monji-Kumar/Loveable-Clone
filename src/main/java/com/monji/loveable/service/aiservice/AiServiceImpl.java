package com.monji.loveable.service.aiservice;

import com.monji.loveable.dto.ai.AiReply;
import com.monji.loveable.dto.projectfile.FileResponseDto;
import com.monji.loveable.entity.chat.ChatMessage;
import com.monji.loveable.enums.ChatMessageRole;
import com.monji.loveable.service.filestorageservice.ProjectFileService;
import com.monji.loveable.tools.FileReadTool;
import com.monji.loveable.util.PromptUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final ChatClient chatClient;
    private final ProjectFileService projectFileService;

    @Override
    public AiReply reply(Long projectId, List<ChatMessage> history) {
        ChatResponse chatResponse = prompt(projectId, history).call().chatResponse();
        Integer tokens = chatResponse.getMetadata().getUsage().getTotalTokens();
        return new AiReply(chatResponse.getResult().getOutput().getText(), tokens == null ? 0 : tokens);
    }

    @Override
    public AiReply stream(Long projectId, List<ChatMessage> history, Consumer<String> onToken) {
        StringBuilder text = new StringBuilder();
        AtomicInteger tokens = new AtomicInteger(0);
        prompt(projectId, history).stream().chatResponse()
                .doOnNext(chunk -> {
                    Integer total = chunk.getMetadata().getUsage().getTotalTokens();
                    if(total != null && total > 0) {
                        tokens.set(total);
                    }

                    if(chunk.getResult() == null) {
                        return;
                    }

                    String part = chunk.getResult().getOutput().getText();
                    if (part == null || part.isEmpty()) {
                        return;
                    }
                    text.append(part);
                    onToken.accept(part);
                })
                .blockLast();

        return new AiReply(text.toString(), tokens.get());
    }

    private ChatClient.ChatClientRequestSpec prompt(Long projectId, List<ChatMessage> history) {
        List<Message> messages = history.stream().map(m ->
                m.getRole() == ChatMessageRole.USER ? (Message) new UserMessage(m.getContent())
                : new AssistantMessage(m.getContent())).toList();

        String files = projectFileService.list(projectId).stream().map(FileResponseDto::path)
                .collect(Collectors.joining("\n"));

        return chatClient.prompt()
                .system(PromptUtil.CODE_GENERATION_SYSTEM_PROMPT + "\n ## Project files\n" + files)
                .messages(messages)
                .tools(new FileReadTool(projectFileService, projectId));
    }
}
