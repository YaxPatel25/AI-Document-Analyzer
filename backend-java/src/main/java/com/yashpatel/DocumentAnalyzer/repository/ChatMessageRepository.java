
package com.yashpatel.DocumentAnalyzer.repository;

import com.yashpatel.DocumentAnalyzer.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(
            UUID conversationId
    );
}
