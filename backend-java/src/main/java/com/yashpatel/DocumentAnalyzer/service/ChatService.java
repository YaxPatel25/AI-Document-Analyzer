package com.yashpatel.DocumentAnalyzer.service;

import com.yashpatel.DocumentAnalyzer.entity.ChatConversation;
import com.yashpatel.DocumentAnalyzer.entity.ChatMessage;

import java.util.List;
import java.util.UUID;

public interface ChatService {

    ChatConversation createConversation(String title);

    ChatMessage sendMessage(UUID conversationId, String message);

    List<ChatConversation> getAllConversations();

    List<ChatMessage> getConversationMessages(UUID conversationId);

    void deleteConversation(UUID conversationId);
}
