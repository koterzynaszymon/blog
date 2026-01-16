package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.Follow;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.FollowRepository;
import com.boom.blog.services.FollowService;
import com.boom.blog.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements FollowService {

    private final FollowRepository followRepository;
    private final UserService userService;

    @Override
    @Transactional
    public void follow(UUID followerId, UUID followingId) {
        if (followerId.equals(followingId)) {
            throw new IllegalArgumentException("Users cannot follow themselves");
        }

        User follower = userService.getUserById(followerId);
        User following = userService.getUserById(followingId);

        // Already following - return silently (idempotent)
        if (followRepository.existsByFollowerAndFollowing(follower, following)) {
            return;
        }

        Follow follow = Follow.builder()
                .follower(follower)
                .following(following)
                .build();

        followRepository.save(follow);
    }

    @Override
    @Transactional
    public void unfollow(UUID followerId, UUID followingId) {
        User follower = userService.getUserById(followerId);
        User following = userService.getUserById(followingId);

        // Not following - return silently (idempotent)
        followRepository.findByFollowerAndFollowing(follower, following)
                .ifPresent(followRepository::delete);
    }

    @Override
    public boolean isFollowing(UUID followerId, UUID followingId) {
        User follower = userService.getUserById(followerId);
        User following = userService.getUserById(followingId);
        return followRepository.existsByFollowerAndFollowing(follower, following);
    }

    @Override
    public List<User> getFollowing(UUID userId) {
        User user = userService.getUserById(userId);
        return followRepository.findFollowingByUser(user);
    }

    @Override
    public List<User> getFollowers(UUID userId) {
        User user = userService.getUserById(userId);
        return followRepository.findFollowersByUser(user);
    }

    @Override
    public long getFollowingCount(UUID userId) {
        User user = userService.getUserById(userId);
        return followRepository.countByFollower(user);
    }

    @Override
    public long getFollowersCount(UUID userId) {
        User user = userService.getUserById(userId);
        return followRepository.countByFollowing(user);
    }
}
