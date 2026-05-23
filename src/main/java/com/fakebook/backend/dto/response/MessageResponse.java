package com.fakebook.backend.dto.response;

import com.fakebook.backend.entity.MediaType;
import com.fakebook.backend.entity.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {
    private Long id;
    private Long conversationId;
    private UserResponse sender;
    private String content;
    private String mediaUrl;
    private MediaType mediaType;
    private MessageType messageType;
    @JsonProperty("isRecalled")
    private boolean isRecalled;
    private LocalDateTime createdAt;
    
    @JsonProperty("isRead")
    private boolean isRead;
}
