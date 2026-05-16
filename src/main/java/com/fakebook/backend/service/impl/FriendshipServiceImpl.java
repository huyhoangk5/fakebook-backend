package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.response.UserResponse;
import com.fakebook.backend.entity.Friendship;
import com.fakebook.backend.entity.FriendshipStatus;
import com.fakebook.backend.entity.User;
import com.fakebook.backend.repository.FriendshipRepository;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.service.FriendshipService;
import com.fakebook.backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FriendshipServiceImpl implements FriendshipService {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.fakebook.backend.service.NotificationService notificationService;

    @Override
    @Transactional
    public void sendFriendRequest(Long friendId) {
        User currentUser = getCurrentUser();
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getId().equals(friendId)) {
            throw new RuntimeException("Cannot send friend request to yourself");
        }

        Optional<Friendship> existing = friendshipRepository.findFriendshipBetweenUsers(currentUser, friend);
        if (existing.isPresent()) {
            Friendship f = existing.get();
            if (f.getStatus() == FriendshipStatus.BLOCKED) {
                throw new RuntimeException("Cannot send request to a blocked user");
            }
            if (f.getStatus() == FriendshipStatus.ACCEPTED) {
                throw new RuntimeException("Already friends");
            }
            if (f.getStatus() == FriendshipStatus.PENDING) {
                throw new RuntimeException("Friend request already pending");
            }
        }

        Friendship friendship = Friendship.builder()
                .user(currentUser.getId() < friend.getId() ? currentUser : friend)
                .friend(currentUser.getId() < friend.getId() ? friend : currentUser)
                .status(FriendshipStatus.PENDING)
                .actionUser(currentUser)
                .build();

        friendshipRepository.save(friendship);
        notificationService.sendFriendRequestNotification(friend.getUsername());
    }

    @Override
    @Transactional
    public void acceptFriendRequest(Long requesterId) {
        User currentUser = getCurrentUser();
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, requester)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }

        if (friendship.getActionUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You cannot accept your own friend request");
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setActionUser(currentUser);
        friendshipRepository.save(friendship);
    }

    @Override
    @Transactional
    public void declineFriendRequest(Long requesterId) {
        User currentUser = getCurrentUser();
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, requester)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }

        if (friendship.getActionUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You cannot decline your own friend request");
        }

        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional
    public void cancelFriendRequest(Long friendId) {
        User currentUser = getCurrentUser();
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, friend)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }

        if (!friendship.getActionUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only cancel requests you sent");
        }

        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional
    public void unfriend(Long friendId) {
        User currentUser = getCurrentUser();
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, friend)
                .orElseThrow(() -> new RuntimeException("Friendship not found"));

        if (friendship.getStatus() != FriendshipStatus.ACCEPTED) {
            throw new RuntimeException("You are not friends with this user");
        }

        friendshipRepository.delete(friendship);
    }

    @Override
    @Transactional
    public void blockUser(Long userId) {
        User currentUser = getCurrentUser();
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Friendship> existing = friendshipRepository.findFriendshipBetweenUsers(currentUser, targetUser);
        Friendship friendship;
        if (existing.isPresent()) {
            friendship = existing.get();
            friendship.setStatus(FriendshipStatus.BLOCKED);
            friendship.setActionUser(currentUser);
        } else {
            friendship = Friendship.builder()
                    .user(currentUser.getId() < targetUser.getId() ? currentUser : targetUser)
                    .friend(currentUser.getId() < targetUser.getId() ? targetUser : currentUser)
                    .status(FriendshipStatus.BLOCKED)
                    .actionUser(currentUser)
                    .build();
        }
        friendshipRepository.save(friendship);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId) {
        User currentUser = getCurrentUser();
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, targetUser)
                .orElseThrow(() -> new RuntimeException("Friendship not found"));

        if (friendship.getStatus() != FriendshipStatus.BLOCKED) {
            throw new RuntimeException("User is not blocked");
        }

        if (!friendship.getActionUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only unblock users you blocked");
        }

        friendshipRepository.delete(friendship);
    }

    @Override
    public List<UserResponse> getFriendList(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Friendship> friendships = friendshipRepository.findAllByUserAndStatus(user, FriendshipStatus.ACCEPTED);
        
        List<Long> currentUserFriendIds = SecurityUtils.getCurrentUserUsername() != null ? friendshipRepository.findFriendIds(getCurrentUser().getId()) : new java.util.ArrayList<>();

        return friendships.stream()
                .map(f -> {
                    User friend = f.getUser().getId().equals(userId) ? f.getFriend() : f.getUser();
                    UserResponse resp = mapToUserResponse(friend);
                    if (!currentUserFriendIds.isEmpty() && !friend.getId().equals(getCurrentUser().getId())) {
                        List<Long> targetFriendIds = friendshipRepository.findFriendIds(friend.getId());
                        long mutualCount = targetFriendIds.stream().filter(currentUserFriendIds::contains).count();
                        resp.setMutualFriends(mutualCount);
                    }
                    return resp;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getMyFriendList() {
        User currentUser = getCurrentUser();
        return getFriendList(currentUser.getId());
    }

    @Override
    public List<UserResponse> getPendingRequests() {
        User currentUser = getCurrentUser();
        List<Friendship> pendingRequests = friendshipRepository.findPendingRequests(currentUser, FriendshipStatus.PENDING);

        return pendingRequests.stream()
                .map(f -> mapToUserResponse(f.getActionUser()))
                .collect(Collectors.toList());
    }

    @Override
    public String getFriendshipStatus(Long targetUserId) {
        User currentUser = getCurrentUser();
        if (currentUser.getId().equals(targetUserId)) return "SELF";

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetweenUsers(currentUser, targetUser);
        
        if (friendshipOpt.isEmpty()) return "NONE";
        
        Friendship f = friendshipOpt.get();
        if (f.getStatus() == FriendshipStatus.ACCEPTED) return "FRIENDS";
        if (f.getStatus() == FriendshipStatus.BLOCKED) {
            return f.getActionUser().getId().equals(currentUser.getId()) ? "YOU_BLOCKED" : "THEY_BLOCKED";
        }
        if (f.getStatus() == FriendshipStatus.PENDING) {
            return f.getActionUser().getId().equals(currentUser.getId()) ? "REQUEST_SENT" : "REQUEST_RECEIVED";
        }
        
        return "NONE";
    }

    private User getCurrentUser() {
        String username = SecurityUtils.getCurrentUserUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
}
