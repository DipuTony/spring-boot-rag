package com.rag.service;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentIngestionService {

    private final PdfExtractionService pdfExtractionService;
    private final DocumentChunkingService documentChunkingService;
    private final VectorStorageService vectorStorageService;

    public DocumentIngestionService(
            PdfExtractionService pdfExtractionService,
            DocumentChunkingService documentChunkingService,
            VectorStorageService vectorStorageService) {

        this.pdfExtractionService = pdfExtractionService;
        this.documentChunkingService = documentChunkingService;
        this.vectorStorageService = vectorStorageService;
    }

    public int ingestDocument(MultipartFile file, Long documentId)
            throws IOException {

        // Step 1: Extract PDF text
        String text = pdfExtractionService.extractText(file);

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "PDF does not contain readable text");
        }

        // Step 2: Split text into chunks
        List<String> chunks =
                documentChunkingService.splitText(text);

        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No text chunks generated");
        }

        // Step 3: Store chunks and generate embeddings
        vectorStorageService.storeChunks(
                chunks,
                documentId,
                file.getOriginalFilename()
        );

        return chunks.size();
    }
}