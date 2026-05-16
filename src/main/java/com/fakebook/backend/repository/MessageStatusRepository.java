package com.fakebook.backend.repository;

import com.fakebook.backend.entity.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface MessageStatusRepository extends JpaRepository<MessageStatus, Long> {
    Optional<MessageStatus> findByMessageIdAndUserId(Long messageId, Long userId);
    
    @Modifying
    @Query("UPDATE MessageStatus ms SET ms.readAt = :readAt " +
           "WHERE ms.user.id = :userId AND ms.readAt IS NULL " +
           "AND ms.message.id IN (SELECT m.id FROM Message m WHERE m.conversation.id = :conversationId)")
    void markAllAsRead(Long conversationId, Long userId, LocalDateTime readAt);

    @Query("SELECT COUNT(ms) FROM MessageStatus ms " +
           "WHERE ms.user.id = :userId AND ms.readAt IS NULL")
    long countUnreadMessages(Long userId);

    long countByUserIdAndReadAtIsNullAndMessage_Conversation_Id(Long userId, Long conversationId);
}
