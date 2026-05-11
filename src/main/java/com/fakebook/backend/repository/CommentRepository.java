package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Comment;
import com.fakebook.backend.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Chỉ lấy top-level comments (không phải reply)
    List<Comment> findByPostAndParentIsNullOrderByCreatedAtAsc(Post post);

    // Đếm tổng số comment (bao gồm reply) của 1 bài viết
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.id = :postId")
    long countByPostId(@Param("postId") Long postId);
}
