package com.fakebook.backend.controller;

import com.fakebook.backend.dto.request.CreatePostRequest;
import com.fakebook.backend.dto.response.ApiResponse;
import com.fakebook.backend.dto.response.PostResponse;
import com.fakebook.backend.entity.ReactionType;
import com.fakebook.backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public ApiResponse<PostResponse> createPost(@RequestBody CreatePostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .message("Đăng bài thành công")
                .data(postService.createPost(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<PostResponse> updatePost(@PathVariable Long id, @RequestBody CreatePostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .message("Cập nhật bài viết thành công")
                .data(postService.updatePost(id, request))
                .build();
    }

    @GetMapping
    public ApiResponse<List<PostResponse>> getAllPosts() {
        return ApiResponse.<List<PostResponse>>builder()
                .success(true)
                .message("Lấy danh sách bài viết thành công")
                .data(postService.getAllPosts())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PostResponse> getPostById(@PathVariable Long id) {
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .data(postService.getPostById(id))
                .build();
    }

    @GetMapping("/user/{username}")
    public ApiResponse<List<PostResponse>> getUserPosts(@PathVariable String username) {
        return ApiResponse.<List<PostResponse>>builder()
                .success(true)
                .message("Lấy danh sách bài viết của người dùng thành công")
                .data(postService.getUserPosts(username))
                .build();
    }

    @PostMapping("/{id}/reaction")
    public ApiResponse<PostResponse> toggleReaction(@PathVariable Long id, @RequestParam ReactionType type) {
        PostResponse response = postService.toggleReaction(id, type);
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .message("Phản hồi thành công")
                .data(response)
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Xóa bài viết thành công")
                .build();
    }

    @PostMapping("/{id}/save")
    public ApiResponse<PostResponse> toggleSavePost(@PathVariable Long id) {
        PostResponse response = postService.toggleSavePost(id);
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .message("Thao tác thành công")
                .data(response)
                .build();
    }

    @GetMapping("/saved")
    public ApiResponse<List<PostResponse>> getSavedPosts() {
        return ApiResponse.<List<PostResponse>>builder()
                .success(true)
                .data(postService.getSavedPosts())
                .build();
    }
    @PostMapping("/{id}/share")
    public ApiResponse<PostResponse> sharePost(@PathVariable Long id, @RequestBody CreatePostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .success(true)
                .message("Chia sẻ bài viết thành công")
                .data(postService.sharePost(id, request))
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<List<PostResponse>> searchPosts(@RequestParam String q) {
        return ApiResponse.<List<PostResponse>>builder()
                .success(true)
                .message("Tìm kiếm bài viết thành công")
                .data(postService.searchPosts(q))
                .build();
    }
    @GetMapping("/{id}/reactions")
    public ApiResponse<List<com.fakebook.backend.dto.response.ReactionResponse>> getReactions(@PathVariable Long id) {
        return ApiResponse.<List<com.fakebook.backend.dto.response.ReactionResponse>>builder()
                .success(true)
                .data(postService.getReactions(id))
                .build();
    }

    @GetMapping("/{id}/shares")
    public ApiResponse<List<com.fakebook.backend.dto.response.UserResponse>> getShares(@PathVariable Long id) {
        return ApiResponse.<List<com.fakebook.backend.dto.response.UserResponse>>builder()
                .success(true)
                .data(postService.getShares(id))
                .build();
    }
}
