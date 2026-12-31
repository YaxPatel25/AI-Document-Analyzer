
package com.yashpatel.DocumentAnalyzer.service.impl;

import com.yashpatel.DocumentAnalyzer.dto.chat.RagResponse;
import com.yashpatel.DocumentAnalyzer.entity.ChatConversation;
import com.yashpatel.DocumentAnalyzer.entity.ChatMessage;
import com.yashpatel.DocumentAnalyzer.entity.ChatMessageSource;
import com.yashpatel.DocumentAnalyzer.entity.enums.ChatRole;
import com.yashpatel.DocumentAnalyzer.repository.ChatConversationRepository;
import com.yashpatel.DocumentAnalyzer.repository.ChatMessageRepository;
import com.yashpatel.DocumentAnalyzer.service.ChatService;
import com.yashpatel.DocumentAnalyzer.service.RagService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final RagService ragService;

    @Override
    @Transactional
    public ChatConversation createConversation(String title) {

        ChatConversation conversation = ChatConversation.builder()
                .title(title == null || title.isBlank()
                        ? "New conversation"
                        : title.trim())
                .build();

        return conversationRepository.save(conversation);
    }

    @Override
    @Transactional
    public ChatMessage sendMessage(
            UUID conversationId,
            String message) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty"
            );
        }

        ChatConversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() ->
                        new RuntimeException("Conversation not found"));


        // 1. Retrieve previous messages BEFORE saving
        // the current user message.
        List<ChatMessage> previousMessages =
                messageRepository
                        .findByConversationIdOrderByCreatedAtAsc(
                                conversationId
                        );

        // 2. Build conversation history.
        StringBuilder history = new StringBuilder();

        int historyStart = Math.max(
                0,
                previousMessages.size() - 10
        );

        for (int i = historyStart; i < previousMessages.size(); i++) {

            ChatMessage previousMessage = previousMessages.get(i);

            history.append(previousMessage.getRole())
                    .append(": ")
                    .append(previousMessage.getContent())
                    .append("\n");
        }

        // 3. Save current user message.
        ChatMessage userMessage = ChatMessage.builder()
                .conversation(conversation)
                .role(ChatRole.USER)
                .content(message.trim())
                .build();

        messageRepository.save(userMessage);

        // 4. Update conversation title.
        if ("New conversation".equals(conversation.getTitle())) {

            String title = message.trim();

            if (title.length() > 60) {
                title = title.substring(0, 57) + "...";
            }

            conversation.setTitle(title);
        }

        conversationRepository.save(conversation);

        // 5. Generate response using conversation-aware RAG.
        RagResponse ragResponse = ragService.answerQuestion(
                message.trim(),
                history.toString()
        );

        ChatMessage assistantMessage = ChatMessage.builder()
                .conversation(conversation)
                .role(ChatRole.ASSISTANT)
                .content(ragResponse.answer())
                .build();

        // Attach retrieved document sources.
        List<ChatMessageSource> sources =
                ragResponse.sources()
                        .stream()
                        .map(source -> ChatMessageSource.builder()
                                .message(assistantMessage)
                                .documentId(source.documentId())
                                .fileName(source.fileName())
                                .chunkIndex(source.chunkIndex())
                                .build())
                        .toList();

        assistantMessage.setSources(sources);

        // Save message and sources together.
        return messageRepository.save(assistantMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatConversation> getAllConversations() {

        return conversationRepository
                .findAllByOrderByUpdatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessage> getConversationMessages(
            UUID conversationId) {

        if (!conversationRepository.existsById(conversationId)) {
            throw new RuntimeException("Conversation not found");
        }

        List<ChatMessage> messages =
                messageRepository
                        .findByConversationIdOrderByCreatedAtAsc(
                                conversationId
                        );

        messages.forEach(message ->
                org.hibernate.Hibernate.initialize(message.getSources())
        );

        return messages;
    }

    @Override
    @Transactional
    public void deleteConversation(UUID conversationId) {

        ChatConversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() ->
                        new RuntimeException("Conversation not found"));

        conversationRepository.delete(conversation);
    }
}
