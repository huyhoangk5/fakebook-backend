package com.fakebook.backend.dto.response;

import com.fakebook.backend.entity.PrivacyStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PostResponse {
    private Long id;
    private String content;
    private List<String> mediaUrls;
    private Long userId;
    private String username;
    private String userFullName;
    private String userAvatarUrl;
    private PrivacyStatus privacyStatus;
    private LocalDateTime createdAt;
    
    @Builder.Default
    private int likeCount = 0;
    @Builder.Default
    private int commentCount = 0;
    @Builder.Default
    private int shareCount = 0;

    // Dùng @JsonProperty để Jackson serialize đúng tên (tránh Lombok bỏ prefix "is")
    @JsonProperty("isLiked")
    @Builder.Default
    private boolean isLiked = false;

    private String reactionType;

    @JsonProperty("isSaved")
    @Builder.Default
    private boolean isSaved = false;

    private List<String> topReactionTypes;
    private PostResponse sharedPost;
    private String feeling;
    private List<UserResponse> mentionedUsers;
}
