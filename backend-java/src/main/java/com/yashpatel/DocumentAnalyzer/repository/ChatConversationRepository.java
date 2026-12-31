package com.yashpatel.DocumentAnalyzer.repository;

import com.yashpatel.DocumentAnalyzer.entity.ChatConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatConversationRepository
        extends JpaRepository<ChatConversation, UUID> {

    List<ChatConversation> findAllByOrderByUpdatedAtDesc();

    @Query("""
        SELECT DISTINCT c
        FROM ChatConversation c
        LEFT JOIN FETCH c.messages
        WHERE c.id = :conversationId
        """)
    Optional<ChatConversation> findByIdWithMessages(
            @Param("conversationId") UUID conversationId
    );
}
