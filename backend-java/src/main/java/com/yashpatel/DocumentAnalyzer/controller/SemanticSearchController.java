
package com.yashpatel.DocumentAnalyzer.controller;

import com.yashpatel.DocumentAnalyzer.service.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    @GetMapping("/{documentId}/search")
    public List<Map<String, Object>> searchDocument(
            @PathVariable(required = false) UUID documentId,
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {

        List<Document> results =
                semanticSearchService.search(
                        query,
                        documentId,
                        topK
                );

        return results.stream()
                .map(document -> Map.<String, Object>of(
                        "content", document.getText(),
                        "metadata", document.getMetadata()
                ))
                .toList();
    }
}
