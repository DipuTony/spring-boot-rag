package com.rag.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rag.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long>{

}
