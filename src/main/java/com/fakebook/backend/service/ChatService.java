package com.fakebook.backend.service;

import com.fakebook.backend.dto.response.ConversationResponse;
import com.fakebook.backend.dto.response.MessageResponse;
import com.fakebook.backend.entity.MediaType;
import com.fakebook.backend.entity.MessageType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ChatService {
    // Conversation
    ConversationResponse getOrCreatePrivateConversation(Long userId1, Long userId2);
    ConversationResponse createGroupConversation(Long creatorId, String name, List<Long> memberIds);
    Page<ConversationResponse> getConversations(Long userId, Pageable pageable);
    void addGroupMember(Long conversationId, Long userId);
    void removeGroupMember(Long conversationId, Long userId);
    void leaveGroup(Long conversationId, Long userId);
    void updateGroupInfo(Long conversationId, String name, String avatarUrl);

    // Message
    MessageResponse sendMessage(Long conversationId, Long senderId, String content, String mediaUrl, MediaType mediaType, MessageType msgType);
    Page<MessageResponse> getMessages(Long conversationId, Long userId, Pageable pageable);
    void recallMessage(Long messageId, Long userId);
    void deleteMessageForMe(Long messageId, Long userId);
    void markAsRead(Long conversationId, Long userId);
    long getUnreadCount(Long userId);
}
