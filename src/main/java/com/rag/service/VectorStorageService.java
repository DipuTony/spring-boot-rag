package com.rag.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class VectorStorageService {

    private final VectorStore vectorStore;

    public VectorStorageService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void storeChunks(
            List<String> chunks,
            Long documentId,
            String fileName) {

        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            String chunk = chunks.get(i);

            Map<String, Object> metadata = Map.of(
                "documentId", documentId,
                "fileName", fileName,
                "chunkIndex", i
            );

            Document vectorDocument = Document.builder()
                    .text(chunk)
                    .metadata(metadata)
                    .build();

            documents.add(vectorDocument);
        }

        vectorStore.add(documents);
    }
}