package com.fakebook.backend.repository;

import com.fakebook.backend.entity.Friendship;
import com.fakebook.backend.entity.FriendshipStatus;
import com.fakebook.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("SELECT f FROM Friendship f WHERE (f.user = :u1 AND f.friend = :u2) OR (f.user = :u2 AND f.friend = :u1)")
    Optional<Friendship> findFriendshipBetweenUsers(@Param("u1") User u1, @Param("u2") User u2);

    @Query("SELECT f FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = :status")
    List<Friendship> findAllByUserAndStatus(@Param("user") User user, @Param("status") FriendshipStatus status);

    @Query("SELECT f FROM Friendship f WHERE (f.user = :user OR f.friend = :user) AND f.status = :status AND f.actionUser != :user")
    List<Friendship> findPendingRequests(@Param("user") User user, @Param("status") FriendshipStatus status);
    
    @Query("SELECT COUNT(f) > 0 FROM Friendship f WHERE ((f.user = :u1 AND f.friend = :u2) OR (f.user = :u2 AND f.friend = :u1)) AND f.status = :status")
    boolean areFriends(@Param("u1") User u1, @Param("u2") User u2, @Param("status") FriendshipStatus status);

    @Query("SELECT CASE WHEN f.user.id = :userId THEN f.friend.id ELSE f.user.id END FROM Friendship f WHERE (f.user.id = :userId OR f.friend.id = :userId) AND f.status = com.fakebook.backend.entity.FriendshipStatus.ACCEPTED")
    List<Long> findFriendIds(@Param("userId") Long userId);

    @Query("SELECT COUNT(f) FROM Friendship f WHERE (f.user.id = :userId OR f.friend.id = :userId) AND f.status = com.fakebook.backend.entity.FriendshipStatus.ACCEPTED")
    long countFriends(@Param("userId") Long userId);
}
