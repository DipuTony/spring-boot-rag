package com.rag.service;

import java.util.List;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.rag.entity.Document;

@Service
public class VectorSearchService {

    private final VectorStore vectorStore;

    public VectorSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<org.springframework.ai.document.Document> search(String query, Long documentId) {

        SearchRequest.Builder requestBuilder = SearchRequest.builder()
                .query(query)
                .topK(5);

        if (documentId != null) {
            requestBuilder.filterExpression(
                    "documentId == " + documentId
            );
        }

        return vectorStore.similaritySearch(requestBuilder.build());
    }
}