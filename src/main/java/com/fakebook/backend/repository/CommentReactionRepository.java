package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Comment;
import com.fakebook.backend.entity.CommentReaction;
import com.fakebook.backend.entity.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentReactionRepository extends JpaRepository<CommentReaction, Long> {

    Optional<CommentReaction> findByCommentIdAndUserId(Long commentId, Long userId);

    long countByComment(Comment comment);

    @Query("SELECT DISTINCT r.type FROM CommentReaction r WHERE r.comment.id = :commentId")
    List<ReactionType> findDistinctReactionTypesByCommentId(@Param("commentId") Long commentId);
}
