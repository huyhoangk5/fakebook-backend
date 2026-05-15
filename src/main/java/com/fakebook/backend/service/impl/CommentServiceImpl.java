package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.request.CommentRequest;
import com.fakebook.backend.dto.response.CommentResponse;
import com.fakebook.backend.entity.*;
import com.fakebook.backend.repository.*;
import com.fakebook.backend.service.CommentService;
import com.fakebook.backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CommentReactionRepository commentReactionRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Override
    public List<CommentResponse> getCommentsByPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        checkPostPrivacy(post);

        return commentRepository.findByPostAndParentIsNullOrderByCreatedAtAsc(post)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommentResponse createComment(Long postId, CommentRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        checkPostPrivacy(post);

        Comment parent = null;
        if (request.getParentId() != null) {
            parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
        }

        Comment comment = Comment.builder()
                .content(request.getContent())
                .post(post)
                .user(user)
                .parent(parent)
                .build();

        if (request.getMentionedUserIds() != null && !request.getMentionedUserIds().isEmpty()) {
            List<User> mentions = userRepository.findAllById(request.getMentionedUserIds());
            comment.setMentionedUsers(mentions);
        }

        return mapToResponse(commentRepository.save(comment));
    }

    private void checkPostPrivacy(Post post) {
        if (post.getPrivacyStatus() == PrivacyStatus.PUBLIC) return;
        
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        if (currentUsername == null) throw new RuntimeException("Unauthorized");
        
        User currentUser = userRepository.findByUsername(currentUsername).orElseThrow();
        if (post.getUser().getId().equals(currentUser.getId())) return;
        
        if (post.getPrivacyStatus() == PrivacyStatus.PRIVATE) {
            throw new RuntimeException("This post is private");
        }
        
        if (post.getPrivacyStatus() == PrivacyStatus.FRIENDS) {
            boolean areFriends = friendshipRepository.areFriends(post.getUser(), currentUser, FriendshipStatus.ACCEPTED);
            if (!areFriends) {
                throw new RuntimeException("Only friends can see this post");
            }
        }
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long commentId, CommentRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized");
        }

        comment.setContent(request.getContent());
        return mapToResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getUsername().equals(currentUsername)) {
            throw new RuntimeException("Unauthorized");
        }

        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    public CommentResponse toggleReaction(Long commentId, ReactionType type) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        Optional<CommentReaction> existing = commentReactionRepository.findByCommentIdAndUserId(commentId, user.getId());

        if (existing.isPresent()) {
            if (existing.get().getType() == type) {
                commentReactionRepository.delete(existing.get());
            } else {
                existing.get().setType(type);
                commentReactionRepository.save(existing.get());
            }
        } else {
            commentReactionRepository.save(CommentReaction.builder()
                    .comment(comment)
                    .user(user)
                    .type(type)
                    .build());
        }

        return mapToResponse(comment);
    }

    private CommentResponse mapToResponse(Comment comment) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        boolean isLiked = false;
        ReactionType reactionType = null;

        if (currentUsername != null) {
            User currentUser = userRepository.findByUsername(currentUsername).orElse(null);
            if (currentUser != null) {
                Optional<CommentReaction> reaction = commentReactionRepository
                        .findByCommentIdAndUserId(comment.getId(), currentUser.getId());
                if (reaction.isPresent()) {
                    isLiked = true;
                    reactionType = reaction.get().getType();
                }
            }
        }

        List<String> topReactionTypes = commentReactionRepository
                .findDistinctReactionTypesByCommentId(comment.getId())
                .stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        // Map replies (chỉ 1 cấp — replies của reply không load thêm)
        List<CommentResponse> replies = comment.getReplies().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .postId(comment.getPost().getId())
                .parentId(comment.getParent() != null ? comment.getParent().getId() : null)
                .parentUsername(comment.getParent() != null ? comment.getParent().getUser().getUsername() : null)
                .parentFullName(comment.getParent() != null ? comment.getParent().getUser().getFullName() : null)
                .userId(comment.getUser().getId())
                .username(comment.getUser().getUsername())
                .userFullName(comment.getUser().getFullName())
                .userAvatarUrl(comment.getUser().getAvatarUrl())
                .reactionCount((int) commentReactionRepository.countByComment(comment))
                .reactionType(reactionType != null ? reactionType.name() : null)
                .topReactionTypes(topReactionTypes)
                .isLiked(isLiked)
                .replies(replies)
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .mentionedUsers(comment.getMentionedUsers() != null ? comment.getMentionedUsers().stream()
                        .map(u -> com.fakebook.backend.dto.response.UserResponse.builder()
                                .id(u.getId())
                                .username(u.getUsername())
                                .fullName(u.getFullName())
                                .avatarUrl(u.getAvatarUrl())
                                .build())
                        .collect(Collectors.toList()) : List.of())
                .build();
    }
}
