package com.fakebook.backend.dto.response;

import com.fakebook.backend.entity.ReactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReactionResponse {
    private String username;
    private String fullName;
    private String avatarUrl;
    private ReactionType type;
}
