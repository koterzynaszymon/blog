package com.boom.blog.services;

import com.boom.blog.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface FollowService {
    void follow(UUID followerId, UUID followingId);
    void unfollow(UUID followerId, UUID followingId);
    boolean isFollowing(UUID followerId, UUID followingId);
    List<User> getFollowing(UUID userId);
    List<User> getFollowers(UUID userId);
    long getFollowingCount(UUID userId);
    long getFollowersCount(UUID userId);
}
