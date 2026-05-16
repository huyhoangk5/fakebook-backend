package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Conversation;
import com.fakebook.backend.entity.ConversationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c JOIN ConversationMember cm ON c.id = cm.conversation.id " +
           "WHERE cm.user.id = :userId " +
           "ORDER BY c.lastMessageAt DESC NULLS LAST")
    Page<Conversation> findByUserIdOrderByLastMessageAtDesc(Long userId, Pageable pageable);

    @Query("SELECT c FROM Conversation c " +
           "WHERE c.type = com.fakebook.backend.entity.ConversationType.PRIVATE " +
           "AND c.id IN (SELECT cm1.conversation.id FROM ConversationMember cm1 WHERE cm1.user.id = :userId1) " +
           "AND c.id IN (SELECT cm2.conversation.id FROM ConversationMember cm2 WHERE cm2.user.id = :userId2)")
    Optional<Conversation> findPrivateConversation(Long userId1, Long userId2);
}
