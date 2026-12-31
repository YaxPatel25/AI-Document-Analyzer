package com.yashpatel.DocumentAnalyzer.service;

import com.yashpatel.DocumentAnalyzer.dto.AIResponse;

public interface AIService {

    AIResponse summarize(String text);

    AIResponse answerQuestion(String question, String context);

    String rewriteQuestion(
            String question,
            String conversationHistory
    );
}
