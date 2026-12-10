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
import com.boom.blog.services.TagService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CategoryService categoryService;

    @Mock
    private TagService tagService;

    @Mock
    private LikeRepository likeRepository;

    @InjectMocks
    private PostServiceImpl postService;

    private User author;
    private Category category;

    @BeforeEach
    void setUp() {
        author = User.builder().id(UUID.randomUUID()).name("Author").build();
        category = new Category();
        category.setId(UUID.randomUUID());
        category.setName("Java");
    }

    private static String words(int count) {
        return "word ".repeat(count).trim();
    }

    private Post existingPost(UUID id) {
        Post post = new Post();
        post.setId(id);
        post.setTitle("Old title");
        post.setContent("old content");
        post.setStatus(PostStatus.DRAFT);
        post.setAuthor(author);
        post.setCategory(category);
        return post;
    }

    @ParameterizedTest(name = "{0} words -> {1} min reading time")
    @CsvSource({"1,1", "150,1", "151,2", "300,2", "301,3"})
    @DisplayName("createPost calculates reading time at 150 words per minute")
    void createPost_calculatesReadingTime(int wordCount, int expectedMinutes) {
        CreatePostRequest request = CreatePostRequest.builder()
                .title("Title")
                .content(words(wordCount))
                .status(PostStatus.PUBLISHED)
                .categoryId(category.getId())
                .tagIds(Set.of())
                .build();
        when(categoryService.getCategoryById(category.getId())).thenReturn(category);
        when(tagService.getTagByIds(request.getTagIds())).thenReturn(List.of());
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        Post created = postService.createPost(author, request);

        assertThat(created.getReadingTime()).isEqualTo(expectedMinutes);
        assertThat(created.getAuthor()).isSameAs(author);
        assertThat(created.getCategory()).isSameAs(category);
        assertThat(created.getStatus()).isEqualTo(PostStatus.PUBLISHED);
    }

    @Test
    @DisplayName("createPost attaches the requested tags")
    void createPost_attachesTags() {
        Tag tag = new Tag();
        tag.setId(UUID.randomUUID());
        Set<UUID> tagIds = Set.of(tag.getId());
        CreatePostRequest request = CreatePostRequest.builder()
                .title("Title")
                .content("Some content")
                .status(PostStatus.DRAFT)
                .categoryId(category.getId())
                .tagIds(tagIds)
                .build();
        when(categoryService.getCategoryById(category.getId())).thenReturn(category);
        when(tagService.getTagByIds(tagIds)).thenReturn(List.of(tag));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        Post created = postService.createPost(author, request);

        assertThat(created.getTags()).containsExactly(tag);
    }

    @Test
    @DisplayName("updatePost forbids editing a post written by someone else")
    void updatePost_throwsWhenNotAuthor() {
        UUID postId = UUID.randomUUID();
        when(postRepository.findById(postId)).thenReturn(Optional.of(existingPost(postId)));
        UpdatePostRequest request = UpdatePostRequest.builder().title("Hacked").build();

        assertThatThrownBy(() -> postService.updatePost(postId, request, UUID.randomUUID()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("only edit your own");

        verify(postRepository, never()).save(any());
    }

    @Test
    @DisplayName("updatePost throws when the post does not exist")
    void updatePost_throwsWhenPostMissing() {
        UUID postId = UUID.randomUUID();
        when(postRepository.findById(postId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.updatePost(postId, new UpdatePostRequest(), author.getId()))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("updatePost updates fields and reading time for the author")
    void updatePost_updatesFieldsForAuthor() {
        UUID postId = UUID.randomUUID();
        Post post = existingPost(postId);
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));
        when(postRepository.save(post)).thenReturn(post);
        UpdatePostRequest request = UpdatePostRequest.builder()
                .title("New title")
                .content(words(200))
                .status(PostStatus.PUBLISHED)
                .categoryId(category.getId())
                .tagIds(new HashSet<>())
                .build();

        Post updated = postService.updatePost(postId, request, author.getId());

        assertThat(updated.getTitle()).isEqualTo("New title");
        assertThat(updated.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(updated.getReadingTime()).isEqualTo(2);
        // category and tags did not change -> no extra lookups needed
        verify(categoryService, never()).getCategoryById(any());
        verify(tagService, never()).getTagByIds(any());
    }

    @Test
    @DisplayName("deletePost forbids a non-author, non-admin user")
    void deletePost_throwsWhenNotAuthorAndNotAdmin() {
        UUID postId = UUID.randomUUID();
        when(postRepository.findById(postId)).thenReturn(Optional.of(existingPost(postId)));

        assertThatThrownBy(() -> postService.deletePost(postId, UUID.randomUUID(), false))
                .isInstanceOf(IllegalStateException.class);

        verify(postRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deletePost lets an admin delete any post and removes likes first")
    void deletePost_adminDeletesLikesThenPost() {
        UUID postId = UUID.randomUUID();
        Post post = existingPost(postId);
        when(postRepository.findById(postId)).thenReturn(Optional.of(post));

        postService.deletePost(postId, UUID.randomUUID(), true);

        InOrder order = inOrder(likeRepository, postRepository);
        order.verify(likeRepository).deleteAllByPostId(postId);
        order.verify(postRepository).delete(post);
    }

    @Test
    @DisplayName("getAllPosts without filters returns only published posts")
    void getAllPosts_withoutFilters_queriesPublishedPosts() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Post> page = new PageImpl<>(List.of(new Post()));
        when(postRepository.findAllByStatus(PostStatus.PUBLISHED, pageable)).thenReturn(page);

        Page<Post> result = postService.getAllPosts(null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("getAllPosts filters by category when categoryId is given")
    void getAllPosts_withCategory_filtersByCategory() {
        Pageable pageable = PageRequest.of(0, 5);
        when(categoryService.getCategoryById(category.getId())).thenReturn(category);
        when(postRepository.findAllByStatusAndCategory(PostStatus.PUBLISHED, category, pageable))
                .thenReturn(Page.empty());

        Page<Post> result = postService.getAllPosts(category.getId(), null, pageable);

        assertThat(result).isEmpty();
        verify(postRepository, never()).findAllByStatus(any(), any());
    }
}
