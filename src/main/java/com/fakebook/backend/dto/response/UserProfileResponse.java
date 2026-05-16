package com.fakebook.backend.dto.response;

import com.fakebook.backend.entity.Gender;
import com.fakebook.backend.entity.PrivacyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String avatarUrl;
    private String coverUrl;
    private String bio;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String occupation;
    private String education;
    private String relationshipStatus;
    private String hobbies;
    private PrivacyStatus privacyStatus;
    private boolean ownAccount;
    private String friendshipStatus;
    private long friendCount;
}
