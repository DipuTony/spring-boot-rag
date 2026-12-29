package com.rag.dto;

public record UploadResponse(
    Long documentId,
    String fileName,
    String status,
    String message
) {}