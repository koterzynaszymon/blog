package com.boom.blog.services;


import com.boom.blog.domain.dtos.AuthResponse;
import org.springframework.security.core.userdetails.UserDetails;

public interface AuthenticationService {
    UserDetails authenticate(String email, String password);
    String generateToken(UserDetails userDetails);
    UserDetails validateToken(String token);
    AuthResponse register(com.boom.blog.domain.dtos.RegisterRequest registerRequest);
}
