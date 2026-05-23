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
