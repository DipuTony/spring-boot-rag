package com.rag.dto;

import java.util.List;

public record AskResponse(
	String answer,
	List<Long> sourceDocumentIds
) {}
