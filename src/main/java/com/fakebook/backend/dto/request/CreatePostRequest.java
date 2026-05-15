package com.fakebook.backend.dto.request;

import com.fakebook.backend.entity.PrivacyStatus;
import lombok.Data;

import java.util.List;

@Data
public class CreatePostRequest {
    private String content;
    private List<String> mediaUrls;
    private PrivacyStatus privacyStatus;
    private String feeling;
    private List<Long> mentionedUserIds;
}
