package com.rag.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

	
	@PostMapping("/upload")
	public String uploadDocument() {
		return "Documet uplaoding";
	}
	
	@GetMapping
	public String getAllUploadingDocuments() {
		return "All uploading doucments";
	}
	
	@GetMapping("/{id}")
	public String getDocumentsById() {
		return "get single doucments";
	}
	
	@DeleteMapping("/{id}")
	public String deleteDocumentsById() {
		return "Delete doucment";
	}
	
	
}
