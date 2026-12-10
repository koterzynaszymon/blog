package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.Comment;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.CommentRepository;
import com.boom.blog.services.PostService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostService postService;

    @InjectMocks
    private CommentServiceImpl commentService;

    private User author;
    private Comment comment;

    @BeforeEach
    void setUp() {
        author = User.builder().id(UUID.randomUUID()).name("Author").build();
        comment = Comment.builder().id(UUID.randomUUID()).content("original").author(author).build();
    }

    @Test
    @DisplayName("createComment attaches the comment to the post and author")
    void createComment_savesCommentForPostAndAuthor() {
        UUID postId = UUID.randomUUID();
        Post post = new Post();
        when(postService.getPost(postId)).thenReturn(post);
        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        Comment result = commentService.createComment(postId, "Nice post!", author);

        assertThat(result.getContent()).isEqualTo("Nice post!");
        assertThat(result.getAuthor()).isSameAs(author);
        assertThat(result.getPost()).isSameAs(post);
    }

    @Test
    @DisplayName("updateComment lets the author edit their own comment")
    void updateComment_updatesContentForAuthor() {
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));
        when(commentRepository.save(comment)).thenReturn(comment);

        Comment result = commentService.updateComment(comment.getId(), "edited", author.getId());

        assertThat(result.getContent()).isEqualTo("edited");
    }

    @Test
    @DisplayName("updateComment forbids editing someone else's comment")
    void updateComment_throwsWhenNotAuthor() {
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.updateComment(comment.getId(), "hack", UUID.randomUUID()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("only edit your own");

        verify(commentRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateComment throws when the comment does not exist")
    void updateComment_throwsWhenNotFound() {
        UUID missing = UUID.randomUUID();
        when(commentRepository.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.updateComment(missing, "x", author.getId()))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("deleteComment forbids a non-author, non-admin user")
    void deleteComment_throwsWhenNotAuthorAndNotAdmin() {
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.deleteComment(comment.getId(), UUID.randomUUID(), false))
                .isInstanceOf(IllegalStateException.class);

        verify(commentRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteComment lets an admin delete any comment")
    void deleteComment_allowsAdmin() {
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));

        commentService.deleteComment(comment.getId(), UUID.randomUUID(), true);

        verify(commentRepository).delete(comment);
    }
}
