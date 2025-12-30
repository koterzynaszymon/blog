package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.Comment;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.CommentRepository;
import com.boom.blog.services.CommentService;
import com.boom.blog.services.PostService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostService postService;

    @Override
    public List<Comment> getCommentsByPostId(UUID postId) {
        return commentRepository.findAllByPostIdOrderByCreatedAtDesc(postId);
    }

    @Override
    @Transactional
    public Comment createComment(UUID postId, String content, User author) {
        Post post = postService.getPost(postId);
        
        Comment comment = Comment.builder()
                .content(content)
                .author(author)
                .post(post)
                .build();
        
        return commentRepository.save(comment);
    }

    @Override
    @Transactional
    public Comment updateComment(UUID commentId, String content, UUID userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + commentId));
        
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new IllegalStateException("You can only edit your own comments");
        }
        
        comment.setContent(content);
        return commentRepository.save(comment);
    }

    @Override
    @Transactional
    public void deleteComment(UUID commentId, UUID userId, boolean isAdmin) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + commentId));
        
        if (!isAdmin && !comment.getAuthor().getId().equals(userId)) {
            throw new IllegalStateException("You can only delete your own comments");
        }
        
        commentRepository.delete(comment);
    }
}
