package com.rag.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.rag.dto.DocumentResponse;
import com.rag.entity.Document;
import com.rag.repository.DocumentRepository;

@Service
public class DocumentService {
	
	private final DocumentRepository documentRepository;
	
	public DocumentService(DocumentRepository documentRepository) {
		this.documentRepository = documentRepository;
	}

	
	public DocumentResponse saveDocument(String fileName, String contentType, Long fileSize) {
		
		Document document = new Document();
		document.setFileName(fileName);
		document.setFileSize(fileSize);
		document.setFileType(contentType);
		document.setStatus("UPLOADED");
		System.out.println("Here "+fileName);
		
		Document savedDoc = documentRepository.save(document);
		return mapToResponse(savedDoc);
	}
	
	public List<Document> viewAllDocument() {
		List<Document> document = documentRepository.findAll();
		return document;
	}
	
	public Optional<Document> viewOneDocument(Long id) {
		Optional<Document> document = documentRepository.findById(id);
		return document;
	}
	
	public Optional<Document> deleteDocument(Long id){
		Optional<Document> document  = documentRepository.findById(id);
		if(document.isPresent()) {
			documentRepository.deleteById(id);
		}
		return document;
	}
	
	 private DocumentResponse mapToResponse(Document document) {
	        return new DocumentResponse(
	                document.getId(),
	                document.getFileName(),
	                document.getFileType(),
	                document.getFileSize(),
	                document.getUploadedAt(),
	                document.getStatus()
	        );
	    }
}
