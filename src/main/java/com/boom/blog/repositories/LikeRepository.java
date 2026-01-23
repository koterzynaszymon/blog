package com.boom.blog.repositories;

import com.boom.blog.domain.entities.Like;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<Like, UUID> {
    
    Optional<Like> findByUserAndPost(User user, Post post);
    
    boolean existsByUserAndPost(User user, Post post);
    
    long countByPost(Post post);
    
    @Modifying
    @Query("DELETE FROM Like l WHERE l.user = :user")
    void deleteAllByUser(@Param("user") User user);
    
    @Modifying
    @Query("DELETE FROM Like l WHERE l.post.id = :postId")
    void deleteAllByPostId(@Param("postId") UUID postId);
}
