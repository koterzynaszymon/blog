package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.CommentRepository;
import com.boom.blog.repositories.FollowRepository;
import com.boom.blog.repositories.LikeRepository;
import com.boom.blog.repositories.UserRepository;
import com.boom.blog.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final FollowRepository followRepository;
    private final LikeRepository likeRepository;

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    @Override
    public User updateUser(UUID id, String name) {
        User user = getUserById(id);
        user.setName(name);
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllUsers();
        }
        return userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        User user = getUserById(id);
        
        // Delete all comments made by this user (on other users' posts)
        commentRepository.deleteAllByAuthor(user);
        
        // Delete all likes made by this user
        likeRepository.deleteAllByUser(user);
        
        // Delete all follow relationships (both as follower and following)
        followRepository.deleteAllByFollower(user);
        followRepository.deleteAllByFollowing(user);
        
        // Delete the user (this will cascade delete their posts, 
        // and posts will cascade delete their comments and likes)
        userRepository.delete(user);
    }
}
