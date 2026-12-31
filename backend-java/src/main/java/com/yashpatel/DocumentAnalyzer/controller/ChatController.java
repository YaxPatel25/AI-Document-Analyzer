package com.yashpatel.DocumentAnalyzer.controller;

import com.yashpatel.DocumentAnalyzer.dto.chat.*;
import com.yashpatel.DocumentAnalyzer.entity.ChatConversation;
import com.yashpatel.DocumentAnalyzer.entity.ChatMessage;
import com.yashpatel.DocumentAnalyzer.service.ChatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // Create a new conversation
    @PostMapping("/conversations")
    public ResponseEntity<ChatConversationResponse> createConversation(
            @Valid @RequestBody(required = false)
            CreateConversationRequest request) {

        String title = request != null ? request.title() : null;

        ChatConversation conversation =
                chatService.createConversation(title);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mapConversation(conversation));
    }

    // Get all conversations
    @GetMapping("/conversations")
    public ResponseEntity<List<ChatConversationResponse>> getAllConversations() {

        List<ChatConversationResponse> conversations =
                chatService.getAllConversations()
                        .stream()
                        .map(this::mapConversation)
                        .toList();

        return ResponseEntity.ok(conversations);
    }

    // Get messages for a conversation
    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable UUID conversationId) {

        List<ChatMessageResponse> messages =
                chatService.getConversationMessages(conversationId)
                        .stream()
                        .map(this::mapMessage)
                        .toList();

        return ResponseEntity.ok(messages);
    }

    // Send a message
    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable UUID conversationId,
            @Valid @RequestBody SendMessageRequest request) {

        ChatMessage response =
                chatService.sendMessage(
                        conversationId,
                        request.message()
                );

        return ResponseEntity.ok(mapMessage(response));
    }

    // Delete a conversation
    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable UUID conversationId) {

        chatService.deleteConversation(conversationId);

        return ResponseEntity.noContent().build();
    }

    private ChatConversationResponse mapConversation(
            ChatConversation conversation) {

        return new ChatConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    private ChatMessageResponse mapMessage(ChatMessage message) {

        List<SourceReference> sources =
                message.getSources()
                        .stream()
                        .map(source -> new SourceReference(
                                source.getDocumentId(),
                                source.getFileName(),
                                source.getChunkIndex(),
                                "/api/documents/"
                                        + source.getDocumentId()
                                        + "/preview",
                                "/api/documents/"
                                        + source.getDocumentId()
                                        + "/download"
                        ))
                        .toList();

        return new ChatMessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt(),
                sources
        );
    }
}