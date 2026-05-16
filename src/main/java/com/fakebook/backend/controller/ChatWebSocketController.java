package com.fakebook.backend.controller;

import com.fakebook.backend.dto.request.SendMessageRequest;
import com.fakebook.backend.dto.response.MessageResponse;
import com.fakebook.backend.entity.ConversationMember;
import com.fakebook.backend.repository.ConversationMemberRepository;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.service.ChatService;
import com.fakebook.backend.service.OnlineStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final ConversationMemberRepository memberRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final OnlineStatusService onlineStatusService;
    private final UserRepository userRepository;

    /**
     * Receives a message that was ALREADY saved via REST API.
     * This endpoint only broadcasts the message to OTHER conversation members via WebSocket.
     * The sender already has the message in their state from the REST response.
     */
    @MessageMapping("/chat.send")
    public void broadcastMessage(@Payload SendMessageRequest request, Principal principal) {
        try {
            if (principal == null) {
                System.err.println("ERROR: Principal is null in broadcastMessage");
                return;
            }
            String senderUsername = principal.getName();
            Long conversationId = request.getConversationId();

            if (conversationId == null) {
                System.err.println("ERROR: conversationId is null");
                return;
            }

            System.out.println("DEBUG WS: Broadcast request from " + senderUsername + " for conv " + conversationId);

            // Get the latest message for this conversation to broadcast
            var messagesPage = chatService.getMessages(
                conversationId,
                userRepository.findByUsername(senderUsername).orElseThrow().getId(),
                org.springframework.data.domain.PageRequest.of(0, 1)
            );

            if (messagesPage.getContent().isEmpty()) {
                System.err.println("ERROR: No messages found for conversation " + conversationId);
                return;
            }

            MessageResponse latestMessage = messagesPage.getContent().get(0);

            // Broadcast to all OTHER members (sender already has it)
            List<ConversationMember> members = memberRepository.findByConversationId(conversationId);
            System.out.println("DEBUG WS: Broadcasting to " + members.size() + " members (excluding sender)");

            for (ConversationMember member : members) {
                String memberUsername = member.getUser().getUsername();
                if (!memberUsername.equals(senderUsername)) {
                    System.out.println("DEBUG WS: -> Sending to " + memberUsername);
                    messagingTemplate.convertAndSendToUser(
                            memberUsername,
                            "/queue/messages",
                            latestMessage
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR in broadcastMessage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @MessageMapping("/chat.typing")
    public void typing(@Payload SendMessageRequest request, Principal principal) {
        try {
            if (principal == null) return;
            String username = principal.getName();
            Long conversationId = request.getConversationId();
            if (conversationId == null) return;

            List<ConversationMember> members = memberRepository.findByConversationId(conversationId);

            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("conversationId", conversationId);
            payload.put("username", username);

            for (ConversationMember member : members) {
                if (!member.getUser().getUsername().equals(username)) {
                    messagingTemplate.convertAndSendToUser(
                            member.getUser().getUsername(),
                            "/queue/typing",
                            payload
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("ERROR in typing: " + e.getMessage());
        }
    }

    @MessageMapping("/chat.online")
    public void onlineHeartbeat(Principal principal) {
        if (principal == null) return;
        String username = principal.getName();
        userRepository.findByUsername(username).ifPresent(user -> {
            onlineStatusService.setOnline(user.getId());
        });
    }
}
