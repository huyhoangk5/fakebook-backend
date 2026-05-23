package com.fakebook.backend.controller;

import com.fakebook.backend.dto.request.CreateGroupRequest;
import com.fakebook.backend.dto.request.SendMessageRequest;
import com.fakebook.backend.dto.response.ApiResponse;
import com.fakebook.backend.dto.response.ConversationResponse;
import com.fakebook.backend.dto.response.MessageResponse;
import com.fakebook.backend.entity.ConversationMember;
import com.fakebook.backend.entity.User;
import com.fakebook.backend.repository.ConversationMemberRepository;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.service.ChatService;
import com.fakebook.backend.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;
    private final ConversationMemberRepository memberRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping("/conversations")
    public ApiResponse<Page<ConversationResponse>> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User currentUser = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.success(chatService.getConversations(currentUser.getId(), pageable));
    }

    @PostMapping("/conversations/private/{userId}")
    public ApiResponse<ConversationResponse> getOrCreatePrivateConversation(@PathVariable Long userId) {
        User currentUser = getCurrentUser();
        return ApiResponse.success(chatService.getOrCreatePrivateConversation(currentUser.getId(), userId));
    }

    @PostMapping("/conversations/group")
    public ApiResponse<ConversationResponse> createGroupConversation(@RequestBody CreateGroupRequest request) {
        User currentUser = getCurrentUser();
        return ApiResponse.success(chatService.createGroupConversation(currentUser.getId(), request.getName(), request.getMemberIds()));
    }

    @GetMapping("/conversations/{id}/messages")
    public ApiResponse<Page<MessageResponse>> getMessages(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User currentUser = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.success(chatService.getMessages(id, currentUser.getId(), pageable));
    }

    @PostMapping("/conversations/{id}/messages")
    public ApiResponse<MessageResponse> sendMessage(@PathVariable Long id, @RequestBody SendMessageRequest request) {
        User currentUser = getCurrentUser();
        MessageResponse messageResponse = chatService.sendMessage(
                id,
                currentUser.getId(),
                request.getContent(),
                request.getMediaUrl(),
                request.getMediaType(),
                request.getMessageType()
        );

        // Broadcast to other members
        List<ConversationMember> members = memberRepository.findByConversationId(id);
        for (ConversationMember member : members) {
            String memberUsername = member.getUser().getUsername();
            if (!memberUsername.equals(currentUser.getUsername())) {
                messagingTemplate.convertAndSendToUser(
                        memberUsername,
                        "/queue/messages",
                        messageResponse
                );
            }
        }

        return ApiResponse.success(messageResponse);
    }

    @PutMapping("/conversations/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        chatService.markAsRead(id, currentUser.getId());
        return ApiResponse.success(null);
    }

    @DeleteMapping("/messages/{id}")
    public ApiResponse<Void> deleteMessageForMe(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        chatService.deleteMessageForMe(id, currentUser.getId());
        return ApiResponse.success(null);
    }

    @PutMapping("/messages/{id}/recall")
    public ApiResponse<Void> recallMessage(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        chatService.recallMessage(id, currentUser.getId());
        return ApiResponse.success(null);
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount() {
        User currentUser = getCurrentUser();
        return ApiResponse.success(chatService.getUnreadCount(currentUser.getId()));
    }

    private User getCurrentUser() {
        String username = SecurityUtils.getCurrentUserUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
