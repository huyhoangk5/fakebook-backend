package com.fakebook.backend.controller;

import com.fakebook.backend.dto.request.CommentRequest;
import com.fakebook.backend.dto.response.ApiResponse;
import com.fakebook.backend.dto.response.CommentResponse;
import com.fakebook.backend.entity.ReactionType;
import com.fakebook.backend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // Lấy tất cả comments của 1 bài viết
    @GetMapping("/posts/{postId}/comments")
    public ApiResponse<List<CommentResponse>> getComments(@PathVariable Long postId) {
        return ApiResponse.<List<CommentResponse>>builder()
                .success(true)
                .data(commentService.getCommentsByPost(postId))
                .build();
    }

    // Tạo comment mới (hoặc reply nếu request có parentId)
    @PostMapping("/posts/{postId}/comments")
    public ApiResponse<CommentResponse> createComment(
            @PathVariable Long postId,
            @RequestBody CommentRequest request) {
        return ApiResponse.<CommentResponse>builder()
                .success(true)
                .message("Bình luận thành công")
                .data(commentService.createComment(postId, request))
                .build();
    }

    // Chỉnh sửa comment
    @PutMapping("/comments/{commentId}")
    public ApiResponse<CommentResponse> updateComment(
            @PathVariable Long commentId,
            @RequestBody CommentRequest request) {
        return ApiResponse.<CommentResponse>builder()
                .success(true)
                .message("Cập nhật bình luận thành công")
                .data(commentService.updateComment(commentId, request))
                .build();
    }

    // Xóa comment
    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Xóa bình luận thành công")
                .build();
    }

    // React với comment
    @PostMapping("/comments/{commentId}/reaction")
    public ApiResponse<CommentResponse> toggleReaction(
            @PathVariable Long commentId,
            @RequestParam ReactionType type) {
        return ApiResponse.<CommentResponse>builder()
                .success(true)
                .data(commentService.toggleReaction(commentId, type))
                .build();
    }
}
