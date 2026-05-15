package com.fakebook.backend.service;

import com.fakebook.backend.dto.request.CreatePostRequest;
import com.fakebook.backend.dto.response.PostResponse;
import com.fakebook.backend.entity.ReactionType;

import java.util.List;

public interface PostService {
    PostResponse createPost(CreatePostRequest request);
    List<PostResponse> getAllPosts();
    List<PostResponse> getUserPosts(String username);
    void deletePost(Long postId);
    PostResponse toggleReaction(Long postId, ReactionType type);
    PostResponse updatePost(Long postId, CreatePostRequest request);
    PostResponse toggleSavePost(Long postId);
    List<PostResponse> getSavedPosts();
    PostResponse sharePost(Long postId, CreatePostRequest request);
    List<PostResponse> searchPosts(String query);
    PostResponse getPostById(Long id);
    List<com.fakebook.backend.dto.response.ReactionResponse> getReactions(Long postId);
    List<com.fakebook.backend.dto.response.UserResponse> getShares(Long postId);
}
