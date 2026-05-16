package com.fakebook.backend.dto.request;

import com.fakebook.backend.entity.MediaType;
import com.fakebook.backend.entity.MessageType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    private Long conversationId;
    private String content;
    private String mediaUrl;
    private MediaType mediaType;
    private MessageType messageType;
}
