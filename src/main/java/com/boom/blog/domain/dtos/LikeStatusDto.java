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
public class LikeStatusDto {
    private UUID postId;
    private long likesCount;
    
    @JsonProperty("isLiked")
    private boolean liked;
}
