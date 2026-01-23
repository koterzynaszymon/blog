package com.boom.blog.services;

import com.boom.blog.domain.dtos.LikeStatusDto;

import java.util.UUID;

public interface LikeService {
    
    void likePost(UUID userId, UUID postId);
    
    void unlikePost(UUID userId, UUID postId);
    
    LikeStatusDto likePostAndGetStatus(UUID userId, UUID postId);
    
    LikeStatusDto unlikePostAndGetStatus(UUID userId, UUID postId);
    
    boolean isPostLikedByUser(UUID userId, UUID postId);
    
    long getLikesCount(UUID postId);
}
