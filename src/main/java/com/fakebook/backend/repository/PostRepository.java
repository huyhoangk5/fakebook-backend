package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Post;
import com.fakebook.backend.entity.PrivacyStatus;
import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("SELECT p FROM Post p WHERE (p.user = :user OR :user MEMBER OF p.mentionedUsers) AND p.privacyStatus = 'PUBLIC' ORDER BY p.createdAt DESC")
    List<Post> findPublicUserPostsWithMentions(@Param("user") User user);
    
    @Query("SELECT p FROM Post p WHERE p.privacyStatus = 'PUBLIC' " +
           "OR p.user = :currentUser " +
           "OR :currentUser MEMBER OF p.mentionedUsers " +
           "OR (p.privacyStatus = 'FRIENDS' AND EXISTS (SELECT f FROM Friendship f WHERE f.status = 'ACCEPTED' AND ((f.user = p.user AND f.friend = :currentUser) OR (f.user = :currentUser AND f.friend = p.user)))) " +
           "ORDER BY p.createdAt DESC")
    List<Post> findFeedPosts(@Param("currentUser") User currentUser);

    @Query("SELECT p FROM Post p WHERE (p.user = :targetUser OR :targetUser MEMBER OF p.mentionedUsers) AND (" +
           "p.privacyStatus = 'PUBLIC' " +
           "OR p.user = :currentUser " +
           "OR (p.privacyStatus = 'FRIENDS' AND EXISTS (SELECT f FROM Friendship f WHERE f.status = 'ACCEPTED' AND ((f.user = p.user AND f.friend = :currentUser) OR (f.user = :currentUser AND f.friend = p.user))))) " +
           "ORDER BY p.createdAt DESC")
    List<Post> findUserPostsWithPrivacy(@Param("targetUser") User targetUser, @Param("currentUser") User currentUser);

    List<Post> findAllByOrderByCreatedAtDesc();

    @Query("SELECT p FROM Post p WHERE LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%')) AND (" +
           "p.privacyStatus = 'PUBLIC' " +
           "OR p.user = :currentUser " +
           "OR (p.privacyStatus = 'FRIENDS' AND EXISTS (SELECT f FROM Friendship f WHERE f.status = 'ACCEPTED' AND ((f.user = p.user AND f.friend = :currentUser) OR (f.user = :currentUser AND f.friend = p.user))))) " +
           "ORDER BY p.createdAt DESC")
    List<Post> searchPostsWithPrivacy(@Param("query") String query, @Param("currentUser") User currentUser);

    long countBySharedPost(Post sharedPost);
    List<Post> findBySharedPostIdOrderByCreatedAtDesc(Long sharedPostId);
}
