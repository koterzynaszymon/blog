package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.Follow;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.FollowRepository;
import com.boom.blog.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FollowServiceImplTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private FollowServiceImpl followService;

    private UUID followerId;
    private UUID followingId;
    private User follower;
    private User following;

    @BeforeEach
    void setUp() {
        followerId = UUID.randomUUID();
        followingId = UUID.randomUUID();
        follower = User.builder().id(followerId).name("Follower").build();
        following = User.builder().id(followingId).name("Following").build();
    }

    @Test
    @DisplayName("follow: a user cannot follow themselves")
    void follow_throwsWhenFollowingSelf() {
        assertThatThrownBy(() -> followService.follow(followerId, followerId))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(followRepository);
    }

    @Test
    @DisplayName("follow: saves a new Follow relationship")
    void follow_savesNewRelationship() {
        when(userService.getUserById(followerId)).thenReturn(follower);
        when(userService.getUserById(followingId)).thenReturn(following);
        when(followRepository.existsByFollowerAndFollowing(follower, following)).thenReturn(false);

        followService.follow(followerId, followingId);

        ArgumentCaptor<Follow> captor = ArgumentCaptor.forClass(Follow.class);
        verify(followRepository).save(captor.capture());
        assertThat(captor.getValue().getFollower()).isSameAs(follower);
        assertThat(captor.getValue().getFollowing()).isSameAs(following);
    }

    @Test
    @DisplayName("follow: is idempotent when already following")
    void follow_doesNothingWhenAlreadyFollowing() {
        when(userService.getUserById(followerId)).thenReturn(follower);
        when(userService.getUserById(followingId)).thenReturn(following);
        when(followRepository.existsByFollowerAndFollowing(follower, following)).thenReturn(true);

        followService.follow(followerId, followingId);

        verify(followRepository, never()).save(any());
    }

    @Test
    @DisplayName("unfollow: deletes an existing relationship")
    void unfollow_deletesExistingRelationship() {
        Follow existing = Follow.builder().follower(follower).following(following).build();
        when(userService.getUserById(followerId)).thenReturn(follower);
        when(userService.getUserById(followingId)).thenReturn(following);
        when(followRepository.findByFollowerAndFollowing(follower, following)).thenReturn(Optional.of(existing));

        followService.unfollow(followerId, followingId);

        verify(followRepository).delete(existing);
    }

    @Test
    @DisplayName("unfollow: is idempotent when not following")
    void unfollow_doesNothingWhenNotFollowing() {
        when(userService.getUserById(followerId)).thenReturn(follower);
        when(userService.getUserById(followingId)).thenReturn(following);
        when(followRepository.findByFollowerAndFollowing(follower, following)).thenReturn(Optional.empty());

        followService.unfollow(followerId, followingId);

        verify(followRepository, never()).delete(any());
    }

    @Test
    @DisplayName("getFollowersCount delegates to the repository")
    void getFollowersCount_returnsRepositoryCount() {
        when(userService.getUserById(followingId)).thenReturn(following);
        when(followRepository.countByFollowing(following)).thenReturn(7L);

        assertThat(followService.getFollowersCount(followingId)).isEqualTo(7L);
    }
}
