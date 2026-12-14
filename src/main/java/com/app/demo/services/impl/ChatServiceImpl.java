package com.app.demo.services.impl;

import com.app.demo.services.ChatService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {
    private final ChatClient chatClient;
    private final QdrantVectorStore vectorStore;
    private final SessionService sessionService;

    @Value("classpath:/promptTemplates/SystemPromptTemplate.st")
    Resource systemPromptTemplate;

    public ChatServiceImpl(ChatClient chatClient, QdrantVectorStore vectorStore, SessionService sessionService) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.sessionService = sessionService;
    }

    @Override
    public String chat(String query, String conversationId) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(3)
                .similarityThreshold(.5)
                .build();
        List<Document> similarDocs = vectorStore.doSimilaritySearch(searchRequest);
        String similarContext = similarDocs.stream().map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));
        System.out.println(similarContext);
        return chatClient.prompt()
                .options(OpenAiChatOptions.builder().maxCompletionTokens(2000))
                .advisors(SessionAdvisors.session(conversationId))
                .advisors(new SimpleLoggerAdvisor())
//                .system(promptSystemSpec -> promptSystemSpec.text(systemPromptTemplate).param("documents",similarContext))
                .user(query)
                .call()
                .content();
    }
}
