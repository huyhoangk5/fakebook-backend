package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.request.CreatePostRequest;
import com.fakebook.backend.dto.response.PostResponse;
import com.fakebook.backend.entity.*;
import com.fakebook.backend.repository.CommentRepository;
import com.fakebook.backend.repository.PostReactionRepository;
import com.fakebook.backend.repository.PostRepository;
import com.fakebook.backend.repository.SavedPostRepository;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.service.PostService;
import com.fakebook.backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostReactionRepository postReactionRepository;

    @Autowired
    private SavedPostRepository savedPostRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Override
    @Transactional
    public PostResponse createPost(CreatePostRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = Post.builder()
                .content(request.getContent())
                .mediaUrls(request.getMediaUrls())
                .user(user)
                .privacyStatus(request.getPrivacyStatus() != null ? request.getPrivacyStatus() : user.getPrivacyStatus())
                .feeling(request.getFeeling())
                .build();

        if (request.getMentionedUserIds() != null && !request.getMentionedUserIds().isEmpty()) {
            List<User> mentions = userRepository.findAllById(request.getMentionedUserIds());
            post.setMentionedUsers(mentions);
        }

        Post savedPost = postRepository.save(post);
        return mapToResponse(savedPost);
    }

    @Override
    public List<PostResponse> getAllPosts() {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        if (currentUsername == null) {
            return postRepository.findAllByOrderByCreatedAtDesc()
                    .stream()
                    .filter(p -> p.getPrivacyStatus() == PrivacyStatus.PUBLIC)
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }
        User currentUser = userRepository.findByUsername(currentUsername).orElseThrow();
        return postRepository.findFeedPosts(currentUser)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponse> getUserPosts(String username) {
        User targetUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        if (currentUsername == null) {
            return postRepository.findPublicUserPostsWithMentions(targetUser)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }

        User currentUser = userRepository.findByUsername(currentUsername).orElseThrow();
        return postRepository.findUserPostsWithPrivacy(targetUser, currentUser)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletePost(Long postId) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        Post post = postRepository.findById(postId).orElseThrow();
        if (!post.getUser().getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized");
        }
        postRepository.delete(post);
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long postId, CreatePostRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        Post post = postRepository.findById(postId).orElseThrow();

        if (!post.getUser().getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized");
        }

        post.setContent(request.getContent());
        if (request.getMediaUrls() != null) {
            post.setMediaUrls(request.getMediaUrls());
        }
        if (request.getPrivacyStatus() != null) {
            post.setPrivacyStatus(request.getPrivacyStatus());
        }

        Post savedPost = postRepository.save(post);
        return mapToResponse(savedPost);
    }

    @Override
    @Transactional
    public PostResponse toggleReaction(Long postId, ReactionType type) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        System.out.println("DEBUG: Toggling reaction for post " + postId + " by user " + user.getId());
        Optional<PostReaction> existingReaction = postReactionRepository.findByPostIdAndUserId(postId, user.getId());
        
        if (existingReaction.isPresent()) {
            System.out.println("DEBUG: Existing reaction found: " + existingReaction.get().getType());
            if (existingReaction.get().getType() == type) {
                System.out.println("DEBUG: Same type, deleting...");
                postReactionRepository.delete(existingReaction.get());
            } else {
                System.out.println("DEBUG: Different type, updating to " + type);
                existingReaction.get().setType(type);
                postReactionRepository.save(existingReaction.get());
            }
        } else {
            System.out.println("DEBUG: No existing reaction, creating new " + type);
            postReactionRepository.save(PostReaction.builder()
                    .post(post)
                    .user(user)
                    .type(type)
                    .build());
        }

        return mapToResponse(post);
    }

    @Override
    @Transactional
    public PostResponse toggleSavePost(Long postId) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();
        Post post = postRepository.findById(postId).orElseThrow();

        Optional<SavedPost> savedPost = savedPostRepository.findByUserAndPost(user, post);
        if (savedPost.isPresent()) {
            savedPostRepository.delete(savedPost.get());
        } else {
            savedPostRepository.save(SavedPost.builder().user(user).post(post).build());
        }

        return mapToResponse(post);
    }

    @Override
    public List<PostResponse> getSavedPosts() {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();
        
        return savedPostRepository.findByUserOrderBySavedAtDesc(user)
                .stream()
                .map(saved -> mapToResponse(saved.getPost()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PostResponse sharePost(Long postId, CreatePostRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();
        Post originalPost = postRepository.findById(postId).orElseThrow();

        Post sharedPost = Post.builder()
                .content(request.getContent())
                .user(user)
                .privacyStatus(request.getPrivacyStatus() != null ? request.getPrivacyStatus() : PrivacyStatus.PUBLIC)
                .sharedPost(originalPost)
                .build();

        Post savedPost = postRepository.save(sharedPost);
        return mapToResponse(savedPost);
    }

    private PostResponse mapToResponse(Post post) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        boolean isLiked = false;
        boolean isSaved = false;
        ReactionType reactionType = null;

        if (currentUsername != null) {
            User currentUser = userRepository.findByUsername(currentUsername).orElse(null);
            if (currentUser != null) {
                Optional<PostReaction> reaction = postReactionRepository.findByPostIdAndUserId(post.getId(), currentUser.getId());
                if (reaction.isPresent()) {
                    isLiked = true;
                    reactionType = reaction.get().getType();
                }
                isSaved = savedPostRepository.existsByUserAndPost(currentUser, post);
            }
        }

        List<String> topReactionTypes = postReactionRepository.findDistinctReactionTypesByPostId(post.getId())
                .stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .content(post.getContent())
                .mediaUrls(post.getMediaUrls())
                .userId(post.getUser().getId())
                .username(post.getUser().getUsername())
                .userFullName(post.getUser().getFullName())
                .userAvatarUrl(post.getUser().getAvatarUrl())
                .privacyStatus(post.getPrivacyStatus())
                .createdAt(post.getCreatedAt())
                .likeCount((int) postReactionRepository.countByPost(post))
                .commentCount((int) commentRepository.countByPostId(post.getId()))
                .shareCount((int) postRepository.countBySharedPost(post))
                .isLiked(isLiked)
                .isSaved(isSaved)
                .reactionType(reactionType != null ? reactionType.name() : null)
                .topReactionTypes(topReactionTypes)
                .sharedPost(post.getSharedPost() != null ? mapToResponse(post.getSharedPost()) : null)
                .feeling(post.getFeeling())
                .mentionedUsers(post.getMentionedUsers() != null ? post.getMentionedUsers().stream()
                        .map(u -> com.fakebook.backend.dto.response.UserResponse.builder()
                                .id(u.getId())
                                .username(u.getUsername())
                                .fullName(u.getFullName())
                                .avatarUrl(u.getAvatarUrl())
                                .build())
                        .collect(Collectors.toList()) : List.of())
                .build();
    }

    @Override
    public List<PostResponse> searchPosts(String query) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User currentUser = userRepository.findByUsername(currentUsername).orElseThrow();
        
        return postRepository.searchPostsWithPrivacy(query, currentUser)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bài viết không tồn tại"));
        return mapToResponse(post);
    }

    @Override
    public List<com.fakebook.backend.dto.response.ReactionResponse> getReactions(Long postId) {
        return postReactionRepository.findByPostId(postId)
                .stream()
                .map(r -> com.fakebook.backend.dto.response.ReactionResponse.builder()
                        .username(r.getUser().getUsername())
                        .fullName(r.getUser().getFullName())
                        .avatarUrl(r.getUser().getAvatarUrl())
                        .type(r.getType())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<com.fakebook.backend.dto.response.UserResponse> getShares(Long postId) {
        return postRepository.findBySharedPostIdOrderByCreatedAtDesc(postId)
                .stream()
                .map(p -> com.fakebook.backend.dto.response.UserResponse.builder()
                        .id(p.getUser().getId())
                        .username(p.getUser().getUsername())
                        .fullName(p.getUser().getFullName())
                        .avatarUrl(p.getUser().getAvatarUrl())
                        .build())
                .collect(Collectors.toList());
    }
}
