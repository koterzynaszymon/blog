package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.UserRepository;
import com.boom.blog.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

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
}
