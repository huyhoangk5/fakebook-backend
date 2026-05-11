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
}
