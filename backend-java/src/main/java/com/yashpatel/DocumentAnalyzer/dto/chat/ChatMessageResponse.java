package com.yashpatel.DocumentAnalyzer.dto.chat;

import com.yashpatel.DocumentAnalyzer.entity.enums.ChatRole;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatMessageResponse(
        UUID id,
        ChatRole role,
        String content,
        Instant createdAt,
        List<SourceReference> sources
) {}