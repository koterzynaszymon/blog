package com.boom.blog.repositories;

import com.boom.blog.domain.entities.Follow;
import com.boom.blog.domain.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FollowRepository extends JpaRepository<Follow, UUID> {
    
    Optional<Follow> findByFollowerAndFollowing(User follower, User following);
    
    boolean existsByFollowerAndFollowing(User follower, User following);
    
    List<Follow> findAllByFollower(User follower);
    
    List<Follow> findAllByFollowing(User following);
    
    long countByFollower(User follower);
    
    long countByFollowing(User following);
    
    void deleteByFollowerAndFollowing(User follower, User following);
    
    void deleteAllByFollower(User follower);
    
    void deleteAllByFollowing(User following);
    
    @Query("SELECT f.following FROM Follow f WHERE f.follower = :user")
    List<User> findFollowingByUser(@Param("user") User user);
    
    @Query("SELECT f.follower FROM Follow f WHERE f.following = :user")
    List<User> findFollowersByUser(@Param("user") User user);
}
