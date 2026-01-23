package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.LikeStatusDto;
import com.boom.blog.services.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/posts/{postId}/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    public ResponseEntity<LikeStatusDto> likePost(
            @PathVariable UUID postId,
            @RequestAttribute UUID userId) {
        LikeStatusDto status = likeService.likePostAndGetStatus(userId, postId);
        return ResponseEntity.ok(status);
    }

    @DeleteMapping
    public ResponseEntity<LikeStatusDto> unlikePost(
            @PathVariable UUID postId,
            @RequestAttribute UUID userId) {
        LikeStatusDto status = likeService.unlikePostAndGetStatus(userId, postId);
        return ResponseEntity.ok(status);
    }

    @GetMapping
    public ResponseEntity<LikeStatusDto> getLikeStatusEndpoint(
            @PathVariable UUID postId,
            @RequestAttribute(required = false) UUID userId) {
        long likesCount = likeService.getLikesCount(postId);
        boolean isLiked = userId != null && likeService.isPostLikedByUser(userId, postId);
        
        LikeStatusDto status = LikeStatusDto.builder()
                .postId(postId)
                .likesCount(likesCount)
                .liked(isLiked)
                .build();
        return ResponseEntity.ok(status);
    }
}
