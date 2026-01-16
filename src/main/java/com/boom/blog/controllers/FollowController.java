package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.UserDto;
import com.boom.blog.domain.dtos.UserProfileDto;
import com.boom.blog.domain.entities.User;
import com.boom.blog.services.FollowService;
import com.boom.blog.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/follows")
@RequiredArgsConstructor
@Slf4j
public class FollowController {

    private final FollowService followService;
    private final UserService userService;

    @PostMapping("/{targetUserId}")
    public ResponseEntity<Void> followUser(
            @PathVariable UUID targetUserId,
            @RequestAttribute UUID userId) {
        followService.follow(userId, targetUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{targetUserId}")
    public ResponseEntity<Void> unfollowUser(
            @PathVariable UUID targetUserId,
            @RequestAttribute UUID userId) {
        followService.unfollow(userId, targetUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check/{targetUserId}")
    public ResponseEntity<Boolean> isFollowing(
            @PathVariable UUID targetUserId,
            @RequestAttribute UUID userId) {
        boolean following = followService.isFollowing(userId, targetUserId);
        return ResponseEntity.ok(following);
    }

    @GetMapping("/following")
    public ResponseEntity<List<UserDto>> getMyFollowing(@RequestAttribute UUID userId) {
        List<User> following = followService.getFollowing(userId);
        List<UserDto> dtos = following.stream()
                .map(this::toUserDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/followers")
    public ResponseEntity<List<UserDto>> getMyFollowers(@RequestAttribute UUID userId) {
        List<User> followers = followService.getFollowers(userId);
        List<UserDto> dtos = followers.stream()
                .map(this::toUserDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserDto>> getUserFollowing(@PathVariable UUID userId) {
        List<User> following = followService.getFollowing(userId);
        List<UserDto> dtos = following.stream()
                .map(this::toUserDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserDto>> getUserFollowers(@PathVariable UUID userId) {
        List<User> followers = followService.getFollowers(userId);
        List<UserDto> dtos = followers.stream()
                .map(this::toUserDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/user-profile/{targetUserId}")
    public ResponseEntity<UserProfileDto> getUserProfile(
            @PathVariable UUID targetUserId,
            @RequestAttribute(required = false) UUID userId) {
        
        log.info("Getting profile for targetUserId: {}, current userId: {}", targetUserId, userId);
        
        User user = userService.getUserById(targetUserId);
        
        boolean isFollowing = false;
        if (userId != null && !userId.equals(targetUserId)) {
            isFollowing = followService.isFollowing(userId, targetUserId);
            log.info("isFollowing check: {} -> {} = {}", userId, targetUserId, isFollowing);
        }
        
        UserProfileDto profile = UserProfileDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .followersCount(followService.getFollowersCount(targetUserId))
                .followingCount(followService.getFollowingCount(targetUserId))
                .isFollowing(isFollowing)
                .build();
        
        return ResponseEntity.ok(profile);
    }

    private UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
