package com.fakebook.backend.controller;

import com.fakebook.backend.dto.response.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    public ApiResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("File trống")
                    .build();
        }

        try {
            Path root = Paths.get(uploadPath);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }

            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), root.resolve(filename));

            String fileUrl = "/uploads/" + filename;

            return ApiResponse.<String>builder()
                    .success(true)
                    .message("Upload thành công")
                    .data(fileUrl)
                    .build();
        } catch (IOException e) {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("Lỗi upload: " + e.getMessage())
                    .build();
        }
    }
}
