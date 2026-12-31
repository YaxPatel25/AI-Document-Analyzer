package com.yashpatel.DocumentAnalyzer.dto.chat;

import java.util.UUID;

public record SourceReference(
        UUID documentId,
        String fileName,
        Integer chunkIndex,
        String previewUrl,
        String downloadUrl
) {}