package com.bb.langchain.service;

import com.bb.langchain.domain.ChatMessage;
import com.bb.langchain.domain.KnowledgeDocument;
import com.bb.langchain.mapper.ChatMessageMapper;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.model.output.TokenUsage;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.chat.StreamingResponseHandler;
import dev.langchain4j.data.message.AiMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatLanguageModel chatLanguageModel;
    private final StreamingChatLanguageModel streamingChatLanguageModel;
    private final ChatMessageMapper chatMessageMapper;
    private final KnowledgeService knowledgeService;

    public ChatService(ChatLanguageModel chatLanguageModel,
                       StreamingChatLanguageModel streamingChatLanguageModel,
                       ChatMessageMapper chatMessageMapper,
                       KnowledgeService knowledgeService) {
        this.chatLanguageModel = chatLanguageModel;
        this.streamingChatLanguageModel = streamingChatLanguageModel;
        this.chatMessageMapper = chatMessageMapper;
        this.knowledgeService = knowledgeService;
    }

    public String chat(Long conversationId, String userContent) {
        if (conversationId == null) {
            conversationId = System.currentTimeMillis();
        }

        // 1. 记录用户消息
        ChatMessage userMessageEntity = new ChatMessage();
        userMessageEntity.setConversationId(conversationId);
        userMessageEntity.setRole(ChatMessageType.USER.name().toLowerCase());
        userMessageEntity.setContent(userContent);
        userMessageEntity.setCreatedAt(OffsetDateTime.now());
        chatMessageMapper.insert(userMessageEntity);

        // 2. 简单从历史中取上下文（memory）
        List<ChatMessage> history = chatMessageMapper.listByConversationId(conversationId);
        String historyText = history.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        // 3. 知识库检索（这里仅给出调用示例，embedding 由你接入本地模型生成）
        List<KnowledgeDocument> docs = knowledgeService.searchByEmbedding(null, 3);
        String kbContext = docs.stream()
                .map(KnowledgeDocument::getContent)
                .collect(Collectors.joining("\n---\n"));

        StringBuilder prompt = new StringBuilder();
        prompt.append("下面是和用户的一段对话历史以及你可以参考的知识库内容，请用中文回答用户问题。\n\n");
        if (!history.isEmpty()) {
            prompt.append("【对话历史】\n").append(historyText).append("\n\n");
        }
        if (!docs.isEmpty()) {
            prompt.append("【知识库内容】\n").append(kbContext).append("\n\n");
        }
        prompt.append("【当前用户问题】\n").append(userContent);

        String answer = chatLanguageModel.generate(UserMessage.from(prompt.toString()));

        // 4. 记录助手回复
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setConversationId(conversationId);
        assistantMessage.setRole(ChatMessageType.ASSISTANT.name().toLowerCase());
        assistantMessage.setContent(answer);
        assistantMessage.setCreatedAt(OffsetDateTime.now());
        chatMessageMapper.insert(assistantMessage);

        return answer;
    }

    /**
     * 真正的流式对话：通过回调把 token/文本片段一边生成一边推送出去。
     */
    public void chatStream(Long conversationId,
                           String userContent,
                           java.util.function.Consumer<String> onToken,
                           Runnable onComplete,
                           java.util.function.Consumer<Throwable> onError) {
        if (conversationId == null) {
            conversationId = System.currentTimeMillis();
        }

        // 1. 记录用户消息
        ChatMessage userMessageEntity = new ChatMessage();
        userMessageEntity.setConversationId(conversationId);
        userMessageEntity.setRole(ChatMessageType.USER.name().toLowerCase());
        userMessageEntity.setContent(userContent);
        userMessageEntity.setCreatedAt(OffsetDateTime.now());
        chatMessageMapper.insert(userMessageEntity);

        // 2. 取历史上下文（memory）
        List<ChatMessage> history = chatMessageMapper.listByConversationId(conversationId);
        String historyText = history.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        // 3. 知识库检索（同上，embedding 由你接入本地模型生成后传入）
        List<KnowledgeDocument> docs = knowledgeService.searchByEmbedding(null, 3);
        String kbContext = docs.stream()
                .map(KnowledgeDocument::getContent)
                .collect(Collectors.joining("\n---\n"));

        StringBuilder prompt = new StringBuilder();
        prompt.append("下面是和用户的一段对话历史以及你可以参考的知识库内容，请用中文回答用户问题。\n\n");
        if (!history.isEmpty()) {
            prompt.append("【对话历史】\n").append(historyText).append("\n\n");
        }
        if (!docs.isEmpty()) {
            prompt.append("【知识库内容】\n").append(kbContext).append("\n\n");
        }
        prompt.append("【当前用户问题】\n").append(userContent);

        StringBuilder answerBuilder = new StringBuilder();

        streamingChatLanguageModel.generate(UserMessage.from(prompt.toString()),
                new StreamingResponseHandler<AiMessage>() {
                    @Override
                    public void onNext(String token) {
                        answerBuilder.append(token);
                        if (onToken != null) {
                            onToken.accept(token);
                        }
                    }

                    @Override
                    public void onComplete(Response<AiMessage> response) {
                        // 把完整回复落库
                        ChatMessage assistantMessage = new ChatMessage();
                        assistantMessage.setConversationId(conversationId);
                        assistantMessage.setRole(ChatMessageType.ASSISTANT.name().toLowerCase());
                        assistantMessage.setContent(answerBuilder.toString());
                        assistantMessage.setCreatedAt(OffsetDateTime.now());
                        chatMessageMapper.insert(assistantMessage);

                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }

                    @Override
                    public void onError(Throwable error) {
                        if (onError != null) {
                            onError.accept(error);
                        }
                    }
                });
    }
}


