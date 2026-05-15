package com.fakebook.backend.controller;

import com.fakebook.backend.dto.ApiResponse;
import com.fakebook.backend.dto.request.UpdateProfileRequest;
import com.fakebook.backend.dto.response.UserProfileResponse;
import com.fakebook.backend.service.FileStorageService;
import com.fakebook.backend.service.UserService;
import com.fakebook.backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{username}")
    public ApiResponse<UserProfileResponse> getProfile(@PathVariable String username) {
        System.out.println("========================================");
        System.out.println("RECEIVING GET PROFILE REQUEST FOR: " + username);
        System.out.println("========================================");
        return ApiResponse.<UserProfileResponse>builder()
                .success(true)
                .message("Lấy thông tin profile thành công")
                .data(userService.getProfile(username))
                .build();
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getMyProfile() {
        String currentUsername = SecurityUtils.getCurrentUserUsername();
        return ApiResponse.<UserProfileResponse>builder()
                .success(true)
                .message("Lấy thông tin cá nhân thành công")
                .data(userService.getProfile(currentUsername))
                .build();
    }

    @PutMapping("/update")
    public ApiResponse<UserProfileResponse> updateProfile(@RequestBody UpdateProfileRequest request) {
        return ApiResponse.<UserProfileResponse>builder()
                .success(true)
                .message("Cập nhật thông tin thành công")
                .data(userService.updateProfile(request))
                .build();
    }

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload-avatar")
    public ApiResponse<String> uploadAvatar(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String fileUrl = fileStorageService.storeFile(file);
        userService.updateAvatar(fileUrl);
        return ApiResponse.<String>builder()
                .success(true)
                .message("Upload avatar thành công")
                .data(fileUrl)
                .build();
    }

    @PostMapping("/upload-cover")
    public ApiResponse<String> uploadCover(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String fileUrl = fileStorageService.storeFile(file);
        userService.updateCover(fileUrl);
        return ApiResponse.<String>builder()
                .success(true)
                .message("Upload ảnh bìa thành công")
                .data(fileUrl)
                .build();
    }

    @GetMapping("/suggestions")
    public com.fakebook.backend.dto.ApiResponse<java.util.List<com.fakebook.backend.dto.response.UserResponse>> getSuggestions() {
        return com.fakebook.backend.dto.ApiResponse.<java.util.List<com.fakebook.backend.dto.response.UserResponse>>builder()
                .success(true)
                .message("Lấy danh sách gợi ý thành công")
                .data(userService.getSuggestions())
                .build();
    }

    @GetMapping("/search")
    public com.fakebook.backend.dto.ApiResponse<java.util.List<com.fakebook.backend.dto.response.UserResponse>> searchUsers(@RequestParam String q) {
        return com.fakebook.backend.dto.ApiResponse.<java.util.List<com.fakebook.backend.dto.response.UserResponse>>builder()
                .success(true)
                .message("Tìm kiếm người dùng thành công")
                .data(userService.searchUsers(q))
                .build();
    }
}
