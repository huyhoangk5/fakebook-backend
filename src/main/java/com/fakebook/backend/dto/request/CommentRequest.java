package com.fakebook.backend.dto.request;

import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private Long parentId; // null nếu là top-level comment, có giá trị nếu là reply
    private java.util.List<Long> mentionedUserIds;
}
