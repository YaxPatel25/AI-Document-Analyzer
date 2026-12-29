package com.yashpatel.DocumentAnalyzer.controller;

import com.yashpatel.DocumentAnalyzer.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test/embeddings")
@RequiredArgsConstructor
public class EmbeddingTestController {

    private final EmbeddingService embeddingService;

    @GetMapping
    public Map<String, Object> generateEmbedding(
            @RequestParam String text) {

        float[] embedding =
                embeddingService.generateEmbedding(text);

        return Map.of(
                "dimensions", embedding.length,
                "embedding", embedding
        );
    }
}