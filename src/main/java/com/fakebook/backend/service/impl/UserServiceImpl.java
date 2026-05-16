package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.request.UpdateProfileRequest;
import com.fakebook.backend.dto.response.UserProfileResponse;
import com.fakebook.backend.entity.User;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.service.UserService;
import com.fakebook.backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.fakebook.backend.repository.FriendshipRepository friendshipRepository;

    @Override
    public UserProfileResponse getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        String currentUsername = SecurityUtils.getCurrentUserUsername();
        System.out.println("DEBUG: Profile username = " + user.getUsername());
        System.out.println("DEBUG: Current logged in username = " + currentUsername);

        boolean isOwn = user.getUsername().trim().equalsIgnoreCase(currentUsername != null ? currentUsername.trim() : "");
        System.out.println("DEBUG: Final Comparison Result = " + isOwn);

        String friendshipStatus = "NONE";
        if (currentUsername != null && !isOwn) {
            User currentUser = userRepository.findByUsername(currentUsername).orElse(null);
            if (currentUser != null) {
                com.fakebook.backend.entity.Friendship friendship = friendshipRepository.findFriendshipBetweenUsers(currentUser, user).orElse(null);
                if (friendship != null) {
                    if (friendship.getStatus() == com.fakebook.backend.entity.FriendshipStatus.ACCEPTED) friendshipStatus = "FRIENDS";
                    else if (friendship.getStatus() == com.fakebook.backend.entity.FriendshipStatus.BLOCKED) {
                        friendshipStatus = friendship.getActionUser().getId().equals(currentUser.getId()) ? "YOU_BLOCKED" : "THEY_BLOCKED";
                    } else if (friendship.getStatus() == com.fakebook.backend.entity.FriendshipStatus.PENDING) {
                        friendshipStatus = friendship.getActionUser().getId().equals(currentUser.getId()) ? "REQUEST_SENT" : "REQUEST_RECEIVED";
                    }
                }
            }
        }

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .coverUrl(user.getCoverUrl())
                .bio(user.getBio())
                .dateOfBirth(user.getDateOfBirth())
                .gender(user.getGender())
                .address(user.getAddress())
                .occupation(user.getOccupation())
                .education(user.getEducation())
                .relationshipStatus(user.getRelationshipStatus())
                .hobbies(user.getHobbies())
                .privacyStatus(user.getPrivacyStatus())
                .ownAccount(isOwn)
                .friendshipStatus(friendshipStatus)
                .friendCount(friendshipRepository.countFriends(user.getId()))
                .build();
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getDateOfBirth() != null) user.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getOccupation() != null) user.setOccupation(request.getOccupation());
        if (request.getEducation() != null) user.setEducation(request.getEducation());
        if (request.getRelationshipStatus() != null) user.setRelationshipStatus(request.getRelationshipStatus());
        if (request.getHobbies() != null) user.setHobbies(request.getHobbies());
        if (request.getPrivacyStatus() != null) user.setPrivacyStatus(request.getPrivacyStatus());

        userRepository.save(user);

        return getProfile(currentUsername);
    }

    @Override
    @Transactional
    public void updateAvatar(String avatarUrl) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateCover(String coverUrl) {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();
        user.setCoverUrl(coverUrl);
        userRepository.save(user);
    }

    @Override
    public java.util.List<com.fakebook.backend.dto.response.UserResponse> getSuggestions() {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        User currentUser = userRepository.findByUsername(currentUsername).orElseThrow();
        
        return userRepository.findSuggestions(currentUser.getId(), org.springframework.data.domain.PageRequest.of(0, 10))
                .stream()
                .map(u -> com.fakebook.backend.dto.response.UserResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .fullName(u.getFullName())
                        .avatarUrl(u.getAvatarUrl())
                        .build())
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public java.util.List<com.fakebook.backend.dto.response.UserResponse> searchUsers(String query) {
        return userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(query, query)
                .stream()
                .limit(20)
                .map(u -> com.fakebook.backend.dto.response.UserResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .fullName(u.getFullName())
                        .avatarUrl(u.getAvatarUrl())
                        .build())
                .collect(java.util.stream.Collectors.toList());
    }
}
