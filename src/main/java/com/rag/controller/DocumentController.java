package com.rag.controller;

import com.rag.service.PdfExtractionService;
import com.rag.service.VectorSearchService;
import com.rag.service.VectorStorageService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rag.dto.DocumentResponse;
import com.rag.dto.UploadResponse;
import com.rag.entity.Document;
import com.rag.service.DocumentChunkingService;
import com.rag.service.DocumentIngestionService;
import com.rag.service.DocumentService;
import com.rag.service.EmbeddingService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

	private final PdfExtractionService pdfExtractionService;
	private final DocumentService documentService;
	private final DocumentChunkingService documentChunkingService;
	private final EmbeddingService embeddingService;
	private final VectorStorageService vectorStorageService;
	private final VectorSearchService vectorSearchService;
	private final DocumentIngestionService documentIngestionService;

	public DocumentController(DocumentService documentService, PdfExtractionService pdfExtractionService,
			DocumentChunkingService documentChunkingService, EmbeddingService embeddingService,
			VectorStorageService vectorStorageService, VectorSearchService vectorSearchService, DocumentIngestionService documentIngestionService) {
		this.documentService = documentService;
		this.pdfExtractionService = pdfExtractionService;
		this.documentChunkingService = documentChunkingService;
		this.embeddingService = embeddingService;
		this.vectorStorageService = vectorStorageService;
		this.vectorSearchService = vectorSearchService;
		this.documentIngestionService = documentIngestionService;
	}

	@PostMapping("/upload")
	public ResponseEntity<UploadResponse> uploadDocument(@RequestParam("file") MultipartFile file) {

		try {
			if (file.isEmpty()) {
				return ResponseEntity.badRequest().build();
			}

			if (!"application/pdf".equals(file.getContentType())) {
				return ResponseEntity.badRequest().build();
			}

			// Save document metadata
			DocumentResponse document = documentService.saveDocument(file.getOriginalFilename(), file.getContentType(),
					file.getSize());

			// Extract, chunk and store vectors
			int chunkCount = documentIngestionService.ingestDocument(file, document.id());

			UploadResponse response = new UploadResponse(document.id(), document.fileName(), "PROCESSED",
					"Document indexed successfully. Total chunks: " + chunkCount);

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	@GetMapping
	public List<Document> getAllUploadingDocuments() {
		return documentService.viewAllDocument();
	}

	@GetMapping("/{id}")
	public Optional<Document> getDocumentsById(@PathVariable Long id) {
		return documentService.viewOneDocument(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Object> deleteDocumentsById(@PathVariable Long id) {
		documentService.deleteDocument(id);
		return ResponseEntity.noContent().build();
	}

	// test
	@PostMapping("/extract-text")
	public ResponseEntity<String> extractPdfText(@RequestParam("file") MultipartFile file) {
		try {
			String text = pdfExtractionService.extractText(file);
			return ResponseEntity.ok(text);
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("PDF Extraxtion faild " + e.getMessage());
		}
	}

	@PostMapping("/test-chunking")
	public ResponseEntity<List<String>> testChunking(@RequestParam("file") MultipartFile file) {

		try {
			String text = pdfExtractionService.extractText(file);

			List<String> chunks = documentChunkingService.splitText(text);

			return ResponseEntity.ok(chunks);

		} catch (Exception e) {
			return ResponseEntity.internalServerError().build();
		}
	}

	@PostMapping("/test-embedding")
	public ResponseEntity<?> testEmbedding(@RequestBody String text) {

		float[] embedding = embeddingService.generateEmbedding(text);

		return ResponseEntity.ok(Map.of("dimensions", embedding.length, "sampleValues", Arrays.copyOf(embedding, 5)));
	}

	@PostMapping("/test-vector-store")
	public ResponseEntity<String> testVectorStore(@RequestParam String text) {

		List<String> chunks = documentChunkingService.splitText(text);

		vectorStorageService.storeChunks(chunks, 999L, "test-document.pdf");

		return ResponseEntity.ok("Successfully stored " + chunks.size() + " chunks");
	}

	@PostMapping("/test-vector-search")
	public ResponseEntity<?> testVectorSearch(@RequestParam String question,
			@RequestParam(required = false) Long documentId) {

		List<org.springframework.ai.document.Document> results = vectorSearchService.search(question, documentId);

		return ResponseEntity.ok(results.stream().map(org.springframework.ai.document.Document::getText).toList());
	}

}
