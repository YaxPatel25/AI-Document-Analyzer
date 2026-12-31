
package com.yashpatel.DocumentAnalyzer.service.impl;

import com.yashpatel.DocumentAnalyzer.dto.AIResponse;
import com.yashpatel.DocumentAnalyzer.dto.chat.RagResponse;
import com.yashpatel.DocumentAnalyzer.dto.chat.SourceReference;
import com.yashpatel.DocumentAnalyzer.service.AIService;
import com.yashpatel.DocumentAnalyzer.service.RagService;
import com.yashpatel.DocumentAnalyzer.service.SemanticSearchService;

import lombok.RequiredArgsConstructor;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class RagServiceImpl implements RagService {

    private final SemanticSearchService semanticSearchService;
    private final AIService aiService;

    private static final int TOP_K = 5;

    @Override
    public RagResponse answerQuestion(String question) {
        return answerQuestion(question, "");
    }

    @Override
    public RagResponse answerQuestion(
            String question,
            String conversationHistory) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty"
            );
        }

        // 1. Rewrite the question using conversation history.
        String searchQuery = aiService.rewriteQuestion(
                question,
                conversationHistory
        );

        if (searchQuery == null || searchQuery.isBlank()) {
            searchQuery = question;
        }

        // 2. Search across all uploaded documents.
        List<Document> retrievedChunks =
                semanticSearchService.search(
                        searchQuery,
                        null,
                        TOP_K
                );

        // 3. Handle missing document evidence.
        if (retrievedChunks == null || retrievedChunks.isEmpty()) {
            return new RagResponse(
                    "I couldn't find relevant information in the uploaded documents to answer this question.",
                    List.of(),
                    0,
                    0,
                    0
            );
        }

        // 4. Build document context.
        StringBuilder context = new StringBuilder();

        context.append("CONVERSATION HISTORY:\n")
                .append(conversationHistory == null
                        ? ""
                        : conversationHistory)
                .append("\n\nDOCUMENT EVIDENCE:\n");

        Map<String, SourceReference> uniqueSources =
                new LinkedHashMap<>();

        for (Document chunk : retrievedChunks) {

            Map<String, Object> metadata = chunk.getMetadata();

            String fileName = String.valueOf(
                    metadata.getOrDefault(
                            "fileName",
                            "Unknown document"
                    )
            );

            UUID documentId = null;

            try {
                Object idValue = metadata.get("documentId");

                if (idValue != null) {
                    documentId = UUID.fromString(
                            idValue.toString()
                    );
                }
            } catch (IllegalArgumentException ignored) {
                // Invalid document ID.
            }

            Integer chunkIndex = null;

            try {
                Object indexValue = metadata.get("chunkIndex");

                if (indexValue != null) {
                    chunkIndex = Integer.valueOf(
                            indexValue.toString()
                    );
                }
            } catch (NumberFormatException ignored) {
                // Invalid chunk index.
            }

            context.append("\n\nSOURCE: ")
                    .append(fileName)
                    .append("\nCONTENT:\n")
                    .append(chunk.getText());

            // Only create clickable citations for valid document IDs.
            if (documentId != null) {

                String sourceKey = documentId + ":" + chunkIndex;

                uniqueSources.putIfAbsent(
                        sourceKey,
                        new SourceReference(
                                documentId,
                                fileName,
                                chunkIndex,
                                "/api/documents/" + documentId + "/preview",
                                "/api/documents/" + documentId + "/download"
                        )
                );
            }
        }

        // 5. Generate answer using original question.
        AIResponse aiResponse = aiService.answerQuestion(
                question,
                context.toString()
        );

        // 6. Return answer and unique source references.
        return new RagResponse(
                aiResponse.summary(),
                new ArrayList<>(uniqueSources.values()),
                aiResponse.promptTokens(),
                aiResponse.completionTokens(),
                aiResponse.totalTokens()
        );
    }
}
