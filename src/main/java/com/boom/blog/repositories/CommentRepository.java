package com.boom.blog.repositories;

import com.boom.blog.domain.entities.Comment;
import com.boom.blog.domain.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {
    List<Comment> findAllByPostIdOrderByCreatedAtDesc(UUID postId);
    long countByPostId(UUID postId);
    void deleteAllByAuthor(User author);
}
