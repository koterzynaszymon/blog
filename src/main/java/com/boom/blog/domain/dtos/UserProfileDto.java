package com.boom.blog.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileDto {
    private UUID id;
    private String name;
    private String email;
    private String role;
    private long followersCount;
    private long followingCount;
    
    @JsonProperty("isFollowing")
    private boolean isFollowing;
}
