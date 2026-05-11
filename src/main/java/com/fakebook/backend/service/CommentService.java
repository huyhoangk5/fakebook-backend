package com.fakebook.backend.service;

import com.fakebook.backend.dto.request.CommentRequest;
import com.fakebook.backend.dto.response.CommentResponse;
import com.fakebook.backend.entity.ReactionType;

import java.util.List;

public interface CommentService {
    List<CommentResponse> getCommentsByPost(Long postId);
    CommentResponse createComment(Long postId, CommentRequest request);
    CommentResponse updateComment(Long commentId, CommentRequest request);
    void deleteComment(Long commentId);
    CommentResponse toggleReaction(Long commentId, ReactionType type);
}
