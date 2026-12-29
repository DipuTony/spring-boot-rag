package com.rag.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import com.rag.dto.AskResponse;

@Service
public class RagService {

    private final VectorSearchService vectorSearchService;
    private final ChatClient chatClient;

    public RagService(
            VectorSearchService vectorSearchService,
            ChatClient.Builder chatClientBuilder) {

        this.vectorSearchService = vectorSearchService;
        this.chatClient = chatClientBuilder.build();
    }

    public AskResponse askQuestion(String question, Long documentId) {

        // 1. Retrieve relevant PDF chunks
        List<Document> relevantChunks =
                vectorSearchService.search(question, documentId);

        if (relevantChunks.isEmpty()) {
            return new AskResponse(
                    "I couldn't find relevant information in the uploaded documents.",
                    List.of()
            );
        }

        // 2. Combine retrieved chunks into context
        String context = relevantChunks.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // 3. Ask OpenAI to answer using retrieved context
        String answer = chatClient.prompt()
                .system("""
                    You are a document question-answering assistant.

                    Answer the user's question using only the
                    information provided in the context.

                    If the answer is not available in the context,
                    clearly say that the uploaded documents do not
                    contain the answer.

                    Do not invent information.
                    """)
                .user("""
                    Context:
                    %s

                    Question:
                    %s
                    """.formatted(context, question))
                .call()
                .content();

        // 4. Collect source document IDs
        List<Long> sourceDocumentIds = relevantChunks.stream()
                .map(doc -> doc.getMetadata().get("documentId"))
                .filter(Number.class::isInstance)
                .map(value -> ((Number) value).longValue())
                .distinct()
                .toList();

        return new AskResponse(answer, sourceDocumentIds);
    }
}