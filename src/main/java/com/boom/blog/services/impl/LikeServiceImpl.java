package com.boom.blog.services.impl;

import com.boom.blog.domain.dtos.LikeStatusDto;
import com.boom.blog.domain.entities.Like;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.LikeRepository;
import com.boom.blog.repositories.PostRepository;
import com.boom.blog.services.LikeService;
import com.boom.blog.services.PostService;
import com.boom.blog.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserService userService;
    private final PostService postService;

    @Override
    @Transactional
    public void likePost(UUID userId, UUID postId) {
        User user = userService.getUserById(userId);
        Post post = postService.getPost(postId);

        // Already liked - return silently (idempotent)
        if (likeRepository.existsByUserAndPost(user, post)) {
            return;
        }

        Like like = Like.builder()
                .user(user)
                .post(post)
                .build();

        likeRepository.save(like);
    }

    @Override
    @Transactional
    public void unlikePost(UUID userId, UUID postId) {
        User user = userService.getUserById(userId);
        Post post = postService.getPost(postId);

        Optional<Like> likeOpt = likeRepository.findByUserAndPost(user, post);
        if (likeOpt.isPresent()) {
            likeRepository.deleteById(likeOpt.get().getId());
        }
    }

    @Override
    @Transactional
    public LikeStatusDto likePostAndGetStatus(UUID userId, UUID postId) {
        User user = userService.getUserById(userId);
        Post post = postService.getPost(postId);

        // Already liked - return current status
        if (!likeRepository.existsByUserAndPost(user, post)) {
            Like like = Like.builder()
                    .user(user)
                    .post(post)
                    .build();
            likeRepository.saveAndFlush(like);
        }

        long likesCount = likeRepository.countByPost(post);
        return LikeStatusDto.builder()
                .postId(postId)
                .likesCount(likesCount)
                .liked(true)
                .build();
    }

    @Override
    @Transactional
    public LikeStatusDto unlikePostAndGetStatus(UUID userId, UUID postId) {
        User user = userService.getUserById(userId);
        Post post = postService.getPost(postId);

        log.info("Attempting to unlike post {} by user {}", postId, userId);
        
        Optional<Like> likeOpt = likeRepository.findByUserAndPost(user, post);
        if (likeOpt.isPresent()) {
            Like like = likeOpt.get();
            log.info("Found like with id: {}", like.getId());
            likeRepository.deleteById(like.getId());
            likeRepository.flush();
            log.info("Deleted like");
        } else {
            log.info("No like found to delete");
        }

        long likesCount = likeRepository.countByPost(post);
        log.info("Likes count after delete: {}", likesCount);
        
        return LikeStatusDto.builder()
                .postId(postId)
                .likesCount(likesCount)
                .liked(false)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isPostLikedByUser(UUID userId, UUID postId) {
        User user = userService.getUserById(userId);
        Post post = postService.getPost(postId);
        return likeRepository.existsByUserAndPost(user, post);
    }

    @Override
    @Transactional(readOnly = true)
    public long getLikesCount(UUID postId) {
        return postRepository.findById(postId)
                .map(likeRepository::countByPost)
                .orElse(0L);
    }
}
