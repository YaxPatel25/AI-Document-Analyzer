package com.yashpatel.DocumentAnalyzer.service;

import org.springframework.ai.document.Document;

import java.util.List;
import java.util.UUID;

public interface SemanticSearchService {

    List<Document> search(String query, UUID documentId, int topK);
}