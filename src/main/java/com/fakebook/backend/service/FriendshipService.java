package com.fakebook.backend.service;

import com.fakebook.backend.entity.Friendship;
import com.fakebook.backend.entity.User;
import com.fakebook.backend.dto.response.UserResponse;

import java.util.List;

public interface FriendshipService {
    void sendFriendRequest(Long friendId);
    void acceptFriendRequest(Long requesterId);
    void declineFriendRequest(Long requesterId);
    void cancelFriendRequest(Long friendId);
    void unfriend(Long friendId);
    void blockUser(Long userId);
    void unblockUser(Long userId);
    List<UserResponse> getFriendList(Long userId);
    List<UserResponse> getMyFriendList();
    List<UserResponse> getPendingRequests();
    String getFriendshipStatus(Long targetUserId);
}
