package com.yashpatel.DocumentAnalyzer.service.impl;

import com.yashpatel.DocumentAnalyzer.entity.DocumentChunk;
import com.yashpatel.DocumentAnalyzer.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VectorStoreServiceImpl implements VectorStoreService {

    private final VectorStore vectorStore;

    @Override
    public void storeChunks(
            UUID documentId,
            List<DocumentChunk> chunks) {

        List<Document> vectorDocuments = chunks.stream()
                .map(chunk -> new Document(
                        chunk.getContent(),
                        Map.of(
                                "documentId", documentId.toString(),
                                "chunkId", chunk.getId().toString(),
                                "chunkIndex", chunk.getChunkIndex(),
                                "fileName", chunk.getDocument()
                                        .getOriginalFileName()
                        )
                ))
                .toList();

        if (!vectorDocuments.isEmpty()) {
            vectorStore.add(vectorDocuments);
        }
    }

    @Override
    public void deleteChunks(UUID documentId) {

        vectorStore.delete(
                "documentId == '" + documentId + "'"
        );
    }
}