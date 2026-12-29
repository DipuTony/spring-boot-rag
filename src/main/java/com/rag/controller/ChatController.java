package com.rag.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rag.dto.AskRequest;
import com.rag.dto.AskResponse;
import com.rag.service.RagService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

	private final RagService ragService;

	ChatController(RagService ragService) {
		this.ragService = ragService;
	}

	@PostMapping("/ask")
	public ResponseEntity<AskResponse> askQuestion(@RequestBody AskRequest request) {

		AskResponse response = ragService.askQuestion(request.question(), request.documenetId());

		return ResponseEntity.ok(response);
	}

	@GetMapping("/history")
	public void chatHistroy() {

	}

}
