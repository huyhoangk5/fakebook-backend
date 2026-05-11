package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Post;
import com.fakebook.backend.entity.PrivacyStatus;
import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUserOrderByCreatedAtDesc(User user);
    
    // Tìm bài viết công khai của tất cả mọi người hoặc bài viết của chính mình/bạn bè (sẽ nâng cấp sau)
    List<Post> findAllByOrderByCreatedAtDesc();
}
