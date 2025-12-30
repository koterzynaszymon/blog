package com.boom.blog.services;

import com.boom.blog.domain.CreatePostRequest;
import com.boom.blog.domain.UpdatePostRequest;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface PostService {
    Post getPost(UUID id);
    Page<Post> getAllPosts(UUID categoryId, UUID tagId, Pageable pageable);
    List<Post> getDraftPosts(User user);
    Post createPost(User user, CreatePostRequest createPostRequest);
    Post updatePost(UUID id, UpdatePostRequest updatePostRequest, UUID userId);
    void deletePost(UUID id, UUID userId, boolean isAdmin);
}
