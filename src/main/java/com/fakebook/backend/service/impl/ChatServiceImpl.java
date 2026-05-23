package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.response.ConversationResponse;
import com.fakebook.backend.dto.response.MessageResponse;
import com.fakebook.backend.dto.response.UserResponse;
import com.fakebook.backend.entity.*;
import com.fakebook.backend.repository.*;
import com.fakebook.backend.service.ChatService;
import com.fakebook.backend.service.OnlineStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final MessageRepository messageRepository;
    private final MessageStatusRepository messageStatusRepository;
    private final UserRepository userRepository;
    private final OnlineStatusService onlineStatusService;

    @Override
    @Transactional
    public ConversationResponse getOrCreatePrivateConversation(Long userId1, Long userId2) {
        return conversationRepository.findPrivateConversation(userId1, userId2)
                .map(c -> mapToConversationResponse(c, userId1))
                .orElseGet(() -> {
                    User user1 = userRepository.findById(userId1).orElseThrow();
                    User user2 = userRepository.findById(userId2).orElseThrow();

                    Conversation conversation = Conversation.builder()
                            .type(ConversationType.PRIVATE)
                            .creator(user1)
                            .build();
                    conversation = conversationRepository.save(conversation);

                    memberRepository.save(ConversationMember.builder()
                            .conversation(conversation)
                            .user(user1)
                            .role(MemberRole.OWNER)
                            .build());

                    memberRepository.save(ConversationMember.builder()
                            .conversation(conversation)
                            .user(user2)
                            .role(MemberRole.OWNER) // In private chat, both are owners or just members
                            .build());

                    return mapToConversationResponse(conversation, userId1);
                });
    }

    @Override
    @Transactional
    public ConversationResponse createGroupConversation(Long creatorId, String name, List<Long> memberIds) {
        User creator = userRepository.findById(creatorId).orElseThrow();

        Conversation conversation = Conversation.builder()
                .type(ConversationType.GROUP)
                .name(name)
                .creator(creator)
                .build();
        final Conversation savedConversation = conversationRepository.save(conversation);

        // Add creator
        memberRepository.save(ConversationMember.builder()
                .conversation(savedConversation)
                .user(creator)
                .role(MemberRole.OWNER)
                .build());

        // Add members
        for (Long memberId : memberIds) {
            if (memberId.equals(creatorId)) continue;
            userRepository.findById(memberId).ifPresent(user -> {
                memberRepository.save(ConversationMember.builder()
                        .conversation(savedConversation)
                        .user(user)
                        .role(MemberRole.MEMBER)
                        .build());
            });
        }

        return mapToConversationResponse(savedConversation, creatorId);
    }

    @Override
    public Page<ConversationResponse> getConversations(Long userId, Pageable pageable) {
        return conversationRepository.findByUserIdOrderByLastMessageAtDesc(userId, pageable)
                .map(c -> mapToConversationResponse(c, userId));
    }

    @Override
    @Transactional
    public void addGroupMember(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        if (memberRepository.existsByConversationIdAndUserId(conversationId, userId)) {
            return;
        }

        memberRepository.save(ConversationMember.builder()
                .conversation(conversation)
                .user(user)
                .role(MemberRole.MEMBER)
                .build());
    }

    @Override
    @Transactional
    public void removeGroupMember(Long conversationId, Long userId) {
        memberRepository.deleteByConversationIdAndUserId(conversationId, userId);
    }

    @Override
    @Transactional
    public void leaveGroup(Long conversationId, Long userId) {
        memberRepository.deleteByConversationIdAndUserId(conversationId, userId);
    }

    @Override
    @Transactional
    public void updateGroupInfo(Long conversationId, String name, String avatarUrl) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        conversation.setName(name);
        conversation.setAvatarUrl(avatarUrl);
        conversationRepository.save(conversation);
    }

    @Override
    @Transactional
    public MessageResponse sendMessage(Long conversationId, Long senderId, String content, String mediaUrl, MediaType mediaType, MessageType msgType) {
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        User sender = userRepository.findById(senderId).orElseThrow();

        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(content)
                .mediaUrl(mediaUrl)
                .mediaType(mediaType)
                .messageType(msgType)
                .createdAt(LocalDateTime.now())
                .build();
        message = messageRepository.save(message);

        // Update conversation
        conversation.setLastMessageId(message.getId());
        conversation.setLastMessageAt(message.getCreatedAt());
        conversationRepository.save(conversation);

        // Create status for each member
        List<ConversationMember> members = memberRepository.findByConversationId(conversationId);
        for (ConversationMember member : members) {
            MessageStatus status = MessageStatus.builder()
                    .message(message)
                    .user(member.getUser())
                    .readAt(member.getUser().getId().equals(senderId) ? LocalDateTime.now() : null)
                    .build();
            messageStatusRepository.save(status);
        }

        System.out.println("DEBUG: Message saved with ID: " + message.getId());
        return mapToMessageResponse(message, senderId);
    }

    @Override
    public Page<MessageResponse> getMessages(Long conversationId, Long userId, Pageable pageable) {
        return messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable)
                .map(m -> mapToMessageResponse(m, userId));
    }

    @Override
    @Transactional
    public void recallMessage(Long messageId, Long userId) {
        Message message = messageRepository.findById(messageId).orElseThrow();
        if (!message.getSender().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        message.setRecalled(true);
        messageRepository.save(message);
    }

    @Override
    @Transactional
    public void deleteMessageForMe(Long messageId, Long userId) {
        messageStatusRepository.findByMessageIdAndUserId(messageId, userId).ifPresent(status -> {
            status.setDeleted(true);
            messageStatusRepository.save(status);
        });
    }

    @Override
    @Transactional
    public void markAsRead(Long conversationId, Long userId) {
        messageStatusRepository.markAllAsRead(conversationId, userId, LocalDateTime.now());
    }

    @Override
    public long getUnreadCount(Long userId) {
        return messageStatusRepository.countUnreadMessages(userId);
    }

    private ConversationResponse mapToConversationResponse(Conversation conversation, Long currentUserId) {
        String name = conversation.getName();
        String avatarUrl = conversation.getAvatarUrl();
        boolean isOnline = false;

        if (conversation.getType() == ConversationType.PRIVATE) {
            List<ConversationMember> members = memberRepository.findByConversationId(conversation.getId());
            for (ConversationMember member : members) {
                if (!member.getUser().getId().equals(currentUserId)) {
                    name = member.getUser().getFullName();
                    avatarUrl = member.getUser().getAvatarUrl();
                    isOnline = onlineStatusService.isOnline(member.getUser().getId());
                    break;
                }
            }
        }

        String lastMessageContent = null;
        if (conversation.getLastMessageId() != null) {
            lastMessageContent = messageRepository.findById(conversation.getLastMessageId())
                    .map(m -> {
                        if (m.isRecalled()) return "Tin nhắn đã bị thu hồi";
                        if (m.getContent() != null && !m.getContent().isEmpty()) return m.getContent();
                        if (m.getMessageType() == MessageType.IMAGE) return "[Hình ảnh]";
                        if (m.getMessageType() == MessageType.VIDEO) return "[Video]";
                        if (m.getMessageType() == MessageType.VOICE) return "[Tin nhắn thoại]";
                        if (m.getMessageType() == MessageType.FILE) return "[Tệp tin]";
                        return "Đã gửi một tin nhắn";
                    })
                    .orElse(null);
        }

        // Count unread messages for this user in this conversation
        long unreadCount = 0;
        try {
            unreadCount = messageStatusRepository.countByUserIdAndReadAtIsNullAndMessage_Conversation_Id(currentUserId, conversation.getId());
        } catch (Exception e) {
            // fallback: ignore if method doesn't exist yet
        }

        return ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType())
                .name(name)
                .avatarUrl(avatarUrl)
                .lastMessageId(conversation.getLastMessageId())
                .lastMessageContent(lastMessageContent)
                .lastMessageAt(conversation.getLastMessageAt())
                .unreadCount(unreadCount)
                .isOnline(isOnline)
                .build();
    }

    private MessageResponse mapToMessageResponse(Message message, Long currentUserId) {
        boolean isRead = messageStatusRepository.findByMessageIdAndUserId(message.getId(), currentUserId)
                .map(status -> status.getReadAt() != null)
                .orElse(false);

        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversation().getId())
                .sender(UserResponse.builder()
                        .id(message.getSender().getId())
                        .username(message.getSender().getUsername())
                        .fullName(message.getSender().getFullName())
                        .avatarUrl(message.getSender().getAvatarUrl())
                        .build())
                .content(message.isRecalled() ? "Tin nhắn đã bị thu hồi" : message.getContent())
                .mediaUrl(message.getMediaUrl())
                .mediaType(message.getMediaType())
                .messageType(message.getMessageType())
                .isRecalled(message.isRecalled())
                .createdAt(message.getCreatedAt())
                .isRead(isRead)
                .build();
    }
}
