package com.boom.blog.services;

import com.boom.blog.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface UserService {
    User getUserById(UUID id);
    User updateUser(UUID id, String name);
    List<User> getAllUsers();
    List<User> searchUsers(String query);
    void deleteUser(UUID id);
}
