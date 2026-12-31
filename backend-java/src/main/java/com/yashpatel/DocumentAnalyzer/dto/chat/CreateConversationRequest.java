package com.yashpatel.DocumentAnalyzer.dto.chat;

import jakarta.validation.constraints.Size;

public record CreateConversationRequest(

        @Size(max = 100, message = "Conversation title cannot exceed 100 characters")
        String title

) {}