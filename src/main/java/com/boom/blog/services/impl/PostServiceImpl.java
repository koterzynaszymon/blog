package com.boom.blog.services.impl;

import com.boom.blog.domain.CreatePostRequest;
import com.boom.blog.domain.PostStatus;
import com.boom.blog.domain.UpdatePostRequest;
import com.boom.blog.domain.entities.Category;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.Tag;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.LikeRepository;
import com.boom.blog.repositories.PostRepository;
import com.boom.blog.services.CategoryService;
import com.boom.blog.services.PostService;
import com.boom.blog.services.TagService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final LikeRepository likeRepository;

    private static final int WORDS_PER_MINUTE = 150;

    @Override
    public Post getPost(UUID id) {
       return postRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Post not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Post> getAllPosts(UUID categoryId, UUID tagId, Pageable pageable) {
        if(categoryId != null && tagId != null){
            Category category = categoryService.getCategoryById(categoryId);
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndCategoryAndTagsContaining(
                    PostStatus.PUBLISHED,
                    category,
                    tag,
                    pageable
            );
        }
        if(categoryId != null){
            Category category = categoryService.getCategoryById(categoryId);
            return postRepository.findAllByStatusAndCategory(
                    PostStatus.PUBLISHED,
                    category,
                    pageable
            );
        }

        if(tagId != null){
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndTagsContaining(
                    PostStatus.PUBLISHED,
                    tag,
                    pageable
            );
        }

        return postRepository.findAllByStatus(PostStatus.PUBLISHED, pageable);
    }

    @Override
    public List<Post> getDraftPosts(User user) {
        return postRepository.findAllByAuthorAndStatus(user, PostStatus.DRAFT);
    }

    @Override
    public Post createPost(User user, CreatePostRequest createPostRequest) {
        Post newPost = new Post();
        newPost.setTitle(createPostRequest.getTitle());
        newPost.setContent(createPostRequest.getContent());
        newPost.setStatus(createPostRequest.getStatus());
        newPost.setAuthor(user);
        newPost.setReadingTime(calculateReadingTime(createPostRequest.getContent()));

        Category category = categoryService.getCategoryById(createPostRequest.getCategoryId());
        newPost.setCategory(category);

        Set<UUID> tagIds = createPostRequest.getTagIds();
        List<Tag> tags = tagService.getTagByIds(tagIds);
        newPost.setTags(new HashSet<>(tags));

        return postRepository.save(newPost);
    }

    @Override
    @Transactional
    public Post updatePost(UUID id, UpdatePostRequest updatePostRequest, UUID userId) {
        Post existingPost = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post doesn't exist with id: " + id));

        // Verify ownership - only the author can edit their post
        if (!existingPost.getAuthor().getId().equals(userId)) {
            throw new IllegalStateException("You can only edit your own posts");
        }

        existingPost.setTitle(updatePostRequest.getTitle());
        existingPost.setContent(updatePostRequest.getContent());
        existingPost.setStatus(updatePostRequest.getStatus());
        existingPost.setReadingTime(calculateReadingTime(updatePostRequest.getContent()));

        UUID updatePostRequestCategoryId = updatePostRequest.getCategoryId();
        if(!existingPost.getCategory().getId().equals(updatePostRequestCategoryId)){
            Category newCategory = categoryService.getCategoryById(updatePostRequestCategoryId);
            existingPost.setCategory(newCategory);
        }

        Set<UUID> existingTagIds = existingPost.getTags().stream().map(Tag::getId).collect(Collectors.toSet());
        Set<UUID> updatePostRequestTagIds = updatePostRequest.getTagIds();

        if(!existingTagIds.equals(updatePostRequestTagIds)){
           List<Tag> newTags = tagService.getTagByIds(updatePostRequestTagIds);
           existingPost.setTags(new HashSet<>(newTags));
        }

        return postRepository.save(existingPost);
    }

    @Override
    @Transactional
    public void deletePost(UUID id, UUID userId, boolean isAdmin) {
        Post post = getPost(id);
        // Admin can delete any post, users can only delete their own posts
        if (!isAdmin && !post.getAuthor().getId().equals(userId)) {
            throw new IllegalStateException("You can only delete your own posts");
        }
        // Delete likes first since we removed cascade
        likeRepository.deleteAllByPostId(id);
        postRepository.delete(post);
    }

    private Integer calculateReadingTime(String content){
        if(content == null || content.isEmpty()){
            return 0;
        }

        int wordCount = content.trim().split("\\s+").length;
        return (int) Math.ceil((double) wordCount / WORDS_PER_MINUTE);
    }
}
