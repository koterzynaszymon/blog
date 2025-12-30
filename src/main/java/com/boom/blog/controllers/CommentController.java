package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.CommentDto;
import com.boom.blog.domain.dtos.CreateCommentRequest;
import com.boom.blog.domain.dtos.UpdateCommentRequest;
import com.boom.blog.domain.dtos.AuthorDto;
import com.boom.blog.domain.entities.Comment;
import com.boom.blog.domain.entities.User;
import com.boom.blog.services.CommentService;
import com.boom.blog.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<CommentDto>> getComments(@PathVariable UUID postId) {
        List<Comment> comments = commentService.getCommentsByPostId(postId);
        List<CommentDto> commentDtos = comments.stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(commentDtos);
    }

    @PostMapping
    public ResponseEntity<CommentDto> createComment(
            @PathVariable UUID postId,
            @Valid @RequestBody CreateCommentRequest request,
            @RequestAttribute UUID userId) {
        User author = userService.getUserById(userId);
        Comment comment = commentService.createComment(postId, request.getContent(), author);
        return new ResponseEntity<>(toDto(comment), HttpStatus.CREATED);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentDto> updateComment(
            @PathVariable UUID postId,
            @PathVariable UUID commentId,
            @Valid @RequestBody UpdateCommentRequest request,
            @RequestAttribute UUID userId) {
        Comment comment = commentService.updateComment(commentId, request.getContent(), userId);
        return ResponseEntity.ok(toDto(comment));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable UUID postId,
            @PathVariable UUID commentId,
            @RequestAttribute UUID userId,
            @RequestAttribute String userRole) {
        boolean isAdmin = "ADMIN".equals(userRole);
        commentService.deleteComment(commentId, userId, isAdmin);
        return ResponseEntity.noContent().build();
    }

    private CommentDto toDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .author(AuthorDto.builder()
                        .id(comment.getAuthor().getId())
                        .name(comment.getAuthor().getName())
                        .build())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}
