package com.fakebook.backend.dto.request;

import com.fakebook.backend.entity.Gender;
import com.fakebook.backend.entity.PrivacyStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private String bio;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String occupation;
    private String education;
    private String relationshipStatus;
    private String hobbies;
    private PrivacyStatus privacyStatus;
}
