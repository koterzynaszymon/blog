package com.boom.blog.services;

import com.boom.blog.domain.entities.Comment;
import com.boom.blog.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface CommentService {
    List<Comment> getCommentsByPostId(UUID postId);
    Comment createComment(UUID postId, String content, User author);
    Comment updateComment(UUID commentId, String content, UUID userId);
    void deleteComment(UUID commentId, UUID userId, boolean isAdmin);
}
