package com.rag.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
	
	@PostMapping("/ask")
	public void ask() {
		
	}
	
	@GetMapping("/history")
	public void chatHistroy() {
		
	}

}
