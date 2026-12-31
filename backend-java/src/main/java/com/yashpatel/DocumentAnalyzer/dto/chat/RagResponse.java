package com.yashpatel.DocumentAnalyzer.dto.chat;

import java.util.List;

public record RagResponse(
        String answer,
        List<SourceReference> sources,
        Integer promptTokens,
        Integer completionTokens,
        Integer totalTokens
) {}