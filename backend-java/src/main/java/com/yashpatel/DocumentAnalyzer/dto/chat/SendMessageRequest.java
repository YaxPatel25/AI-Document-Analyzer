
package com.yashpatel.DocumentAnalyzer.dto.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(

        @NotBlank(message = "Message cannot be empty")
        @Size(max = 10000, message = "Message is too long")
        String message

) {}
