package com.yashpatel.DocumentAnalyzer.service;

import com.yashpatel.DocumentAnalyzer.entity.DocumentChunk;

import java.util.List;
import java.util.UUID;

public interface VectorStoreService {

    void storeChunks(UUID documentId, List<DocumentChunk> chunks);

    void deleteChunks(UUID documentId);
}