package com.fakebook.backend.dto.response;

import com.fakebook.backend.entity.ConversationType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationResponse {
    private Long id;
    private ConversationType type;
    private String name;
    private String avatarUrl;
    private Long lastMessageId;
    private String lastMessageContent;
    private LocalDateTime lastMessageAt;
    private Long unreadCount;
    
    @JsonProperty("isOnline")
    private boolean isOnline; // For private chats
}
