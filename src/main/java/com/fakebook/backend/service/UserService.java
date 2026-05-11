package com.fakebook.backend.service;

import com.fakebook.backend.dto.request.UpdateProfileRequest;
import com.fakebook.backend.dto.response.UserProfileResponse;

public interface UserService {
    UserProfileResponse getProfile(String username);
    UserProfileResponse updateProfile(UpdateProfileRequest request);
    void updateAvatar(String avatarUrl);
    void updateCover(String coverUrl);
}
