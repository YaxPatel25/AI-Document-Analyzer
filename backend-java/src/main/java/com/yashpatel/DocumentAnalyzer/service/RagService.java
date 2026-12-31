package com.yashpatel.DocumentAnalyzer.service;

import com.yashpatel.DocumentAnalyzer.dto.chat.RagResponse;

public interface RagService {

    RagResponse answerQuestion(String question);

    RagResponse answerQuestion(
            String question,
            String conversationHistory
    );
}
