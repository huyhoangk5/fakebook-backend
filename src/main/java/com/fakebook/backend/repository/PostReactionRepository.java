package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Post;
import com.fakebook.backend.entity.PostReaction;
import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.fakebook.backend.entity.ReactionType;
import java.util.List;

import java.util.Optional;

@Repository
public interface PostReactionRepository extends JpaRepository<PostReaction, Long> {
    Optional<PostReaction> findByPostAndUser(Post post, User user);
    Optional<PostReaction> findByPostIdAndUserId(Long postId, Long userId);
    long countByPost(Post post);
    boolean existsByPostAndUser(Post post, User user);

    @Query("SELECT DISTINCT r.type FROM PostReaction r WHERE r.post.id = :postId")
    List<ReactionType> findDistinctReactionTypesByPostId(@Param("postId") Long postId);

    List<PostReaction> findByPostId(Long postId);
}
