package com.yashpatel.DocumentAnalyzer.service.impl;

import com.yashpatel.DocumentAnalyzer.service.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SemanticSearchServiceImpl
        implements SemanticSearchService {

    private final VectorStore vectorStore;

    @Override
    public List<Document> search(
            String query,
            UUID documentId,
            int topK) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException(
                    "topK must be between 1 and 20"
            );
        }

        SearchRequest.Builder searchRequest =
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .similarityThreshold(0.0);

        // Restrict search to a particular document if requested
        if (documentId != null) {
            searchRequest.filterExpression(
                    "documentId == '" + documentId + "'"
            );
        }

        return vectorStore.similaritySearch(
                searchRequest.build()
        );
    }
}