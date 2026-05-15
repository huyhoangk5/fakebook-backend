package com.fakebook.backend.controller;

import com.fakebook.backend.dto.response.ApiResponse;
import com.fakebook.backend.dto.response.UserResponse;
import com.fakebook.backend.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/friendships")
public class FriendshipController {

    @Autowired
    private FriendshipService friendshipService;

    @PostMapping("/request/{friendId}")
    public ResponseEntity<ApiResponse<Void>> sendFriendRequest(@PathVariable Long friendId) {
        friendshipService.sendFriendRequest(friendId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Friend request sent successfully")
                .build());
    }

    @PostMapping("/accept/{requesterId}")
    public ResponseEntity<ApiResponse<Void>> acceptFriendRequest(@PathVariable Long requesterId) {
        friendshipService.acceptFriendRequest(requesterId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Friend request accepted")
                .build());
    }

    @PostMapping("/decline/{requesterId}")
    public ResponseEntity<ApiResponse<Void>> declineFriendRequest(@PathVariable Long requesterId) {
        friendshipService.declineFriendRequest(requesterId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Friend request declined")
                .build());
    }

    @PostMapping("/cancel/{friendId}")
    public ResponseEntity<ApiResponse<Void>> cancelFriendRequest(@PathVariable Long friendId) {
        friendshipService.cancelFriendRequest(friendId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Friend request cancelled")
                .build());
    }

    @PostMapping("/unfriend/{friendId}")
    public ResponseEntity<ApiResponse<Void>> unfriend(@PathVariable Long friendId) {
        friendshipService.unfriend(friendId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Unfriended successfully")
                .build());
    }

    @PostMapping("/block/{userId}")
    public ResponseEntity<ApiResponse<Void>> blockUser(@PathVariable Long userId) {
        friendshipService.blockUser(userId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("User blocked successfully")
                .build());
    }

    @PostMapping("/unblock/{userId}")
    public ResponseEntity<ApiResponse<Void>> unblockUser(@PathVariable Long userId) {
        friendshipService.unblockUser(userId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("User unblocked successfully")
                .build());
    }

    @GetMapping("/friends/{userId}")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getFriendList(@PathVariable Long userId) {
        List<UserResponse> friends = friendshipService.getFriendList(userId);
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .data(friends)
                .build());
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getPendingRequests() {
        List<UserResponse> requests = friendshipService.getPendingRequests();
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .data(requests)
                .build());
    }

    @GetMapping("/my-friends")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getMyFriends() {
        List<UserResponse> friends = friendshipService.getMyFriendList();
        return ResponseEntity.ok(ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .data(friends)
                .build());
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<ApiResponse<String>> getFriendshipStatus(@PathVariable Long userId) {
        String status = friendshipService.getFriendshipStatus(userId);
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .data(status)
                .build());
    }
}
