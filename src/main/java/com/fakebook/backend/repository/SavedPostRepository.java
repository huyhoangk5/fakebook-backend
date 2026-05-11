package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Post;
import com.fakebook.backend.entity.SavedPost;
import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedPostRepository extends JpaRepository<SavedPost, Long> {
    Optional<SavedPost> findByUserAndPost(User user, Post post);
    List<SavedPost> findByUserOrderBySavedAtDesc(User user);
    boolean existsByUserAndPost(User user, Post post);
}
