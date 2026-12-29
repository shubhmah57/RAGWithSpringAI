package com.example.rag.demorag.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class RagQueryService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final Resource systemPromptTemplate;

    public RagQueryService(
            ChatClient chatClient,
            VectorStore vectorStore,
            @Value("classpath:/prompt-template.st") Resource systemPromptTemplate) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.systemPromptTemplate = systemPromptTemplate;
    }

    public String answer(String prompt, String conversationId) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(prompt)
                .topK(3)
                .build();

        List<String> retrievedDocuments = vectorStore.similaritySearch(searchRequest).stream()
                .map(Document::getText)
                .toList();

        return chatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec
                        .text(systemPromptTemplate)
                        .param("documents", retrievedDocuments)) // Prompt Template updated with retrieved document from quadrant store.
                .advisors(advisorSpec -> advisorSpec
                        .param("chat_memory_conversation_id", conversationId))
                .user(prompt)
                .call()
                .content();
    }
}
