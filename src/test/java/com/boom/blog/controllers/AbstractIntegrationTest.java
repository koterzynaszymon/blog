package com.boom.blog.controllers;

import com.boom.blog.domain.Role;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.UserRepository;
import com.boom.blog.services.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base class for controller integration tests.
 * Boots the full Spring context (H2 in-memory DB, real security filter chain + JWT)
 * and rolls back every test, so tests stay independent of each other.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    protected User createUser(Role role) {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return userRepository.save(User.builder()
                .name("Test " + unique)
                .email("test-" + unique + "@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(role)
                .createdAt(LocalDateTime.now())
                .build());
    }

    /** Value for the {@code Authorization} header of a valid JWT issued for the given user. */
    protected String bearerTokenFor(User user) {
        String token = authenticationService.generateToken(
                userDetailsService.loadUserByUsername(user.getEmail()));
        return "Bearer " + token;
    }
}
