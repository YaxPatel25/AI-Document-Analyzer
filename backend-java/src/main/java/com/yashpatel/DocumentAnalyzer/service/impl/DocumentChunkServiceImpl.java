
package com.yashpatel.DocumentAnalyzer.service.impl;

import com.yashpatel.DocumentAnalyzer.entity.Document;
import com.yashpatel.DocumentAnalyzer.entity.DocumentChunk;
import com.yashpatel.DocumentAnalyzer.repository.DocumentChunkRepository;
import com.yashpatel.DocumentAnalyzer.repository.DocumentRepository;
import com.yashpatel.DocumentAnalyzer.service.DocumentChunkService;
import com.yashpatel.DocumentAnalyzer.service.VectorStoreService;
import com.yashpatel.DocumentAnalyzer.util.TextChunker;
import com.yashpatel.DocumentAnalyzer.util.TextPreprocessor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class DocumentChunkServiceImpl implements DocumentChunkService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final TextPreprocessor textPreprocessor;
    private final TextChunker textChunker;
    private final VectorStoreService vectorStoreService;

    @Override
    @Transactional
    public List<DocumentChunk> createChunks(UUID documentId, String text) {

        Document document = documentRepository
                .findById(documentId)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));

        // Delete existing vectors and chunks
        vectorStoreService.deleteChunks(documentId);
        documentChunkRepository.deleteByDocumentId(documentId);

        String cleanedText = textPreprocessor.clean(text);

        List<String> chunks = textChunker.chunk(cleanedText);

        List<DocumentChunk> documentChunks = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            String chunkContent = chunks.get(i);

            DocumentChunk chunk = DocumentChunk.builder()
                    .document(document)
                    .chunkIndex(i)
                    .content(chunkContent)
                    .characterCount(chunkContent.length())
                    .build();

            documentChunks.add(chunk);
        }

        List<DocumentChunk> savedChunks =
                documentChunkRepository.saveAll(documentChunks);

        // Generate embeddings and store vectors
        vectorStoreService.storeChunks(documentId, savedChunks);

        return savedChunks;
    }

    @Override
    public List<DocumentChunk> getChunks(UUID documentId) {

        return documentChunkRepository
                .findByDocumentIdOrderByChunkIndex(documentId);
    }
}
