package com.fakebook.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String content;
    private Long postId;
    private Long parentId;
    private String parentUsername;
    private String parentFullName;

    // Author info
    private Long userId;
    private String username;
    private String userFullName;
    private String userAvatarUrl;

    // Reaction info
    private int reactionCount;
    private String reactionType;       // reaction type của current user (null nếu chưa react)
    private List<String> topReactionTypes;

    @JsonProperty("isLiked")
    @Builder.Default
    private boolean isLiked = false;

    // Replies (chỉ load 1 cấp)
    @Builder.Default
    private List<CommentResponse> replies = List.of();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<UserResponse> mentionedUsers;
}
