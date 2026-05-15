package com.fakebook.backend.repository;

import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    java.util.List<User> findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(String fullName, String username);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u WHERE u.id != :currentUserId " +
            "AND u.id NOT IN (SELECT f.friend.id FROM Friendship f WHERE f.user.id = :currentUserId) " +
            "AND u.id NOT IN (SELECT f.user.id FROM Friendship f WHERE f.friend.id = :currentUserId)")
    java.util.List<User> findSuggestions(Long currentUserId, org.springframework.data.domain.Pageable pageable);
}
