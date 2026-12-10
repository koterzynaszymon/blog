package com.boom.blog.services.impl;

import com.boom.blog.domain.Role;
import com.boom.blog.domain.dtos.AuthResponse;
import com.boom.blog.domain.dtos.RegisterRequest;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.UserRepository;
import com.boom.blog.security.BlogUserDetails;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    private static final String SECRET = "unit-test-secret-key-that-is-long-enough-for-hs256!";

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User user;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authenticationService, "secretKey", SECRET);
        user = User.builder()
                .id(UUID.randomUUID())
                .email("jan@example.com")
                .name("Jan")
                .password("encoded")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build();
        userDetails = new BlogUserDetails(user);
    }

    @Test
    @DisplayName("generateToken + validateToken round-trip resolves the same user")
    void tokenRoundTrip_returnsSameUser() {
        when(userDetailsService.loadUserByUsername(user.getEmail())).thenReturn(userDetails);

        String token = authenticationService.generateToken(userDetails);
        UserDetails resolved = authenticationService.validateToken(token);

        assertThat(token).isNotBlank();
        assertThat(resolved.getUsername()).isEqualTo("jan@example.com");
    }

    @Test
    @DisplayName("validateToken rejects a token signed with a different secret")
    void validateToken_rejectsTokenSignedWithOtherSecret() {
        String token = authenticationService.generateToken(userDetails);
        ReflectionTestUtils.setField(authenticationService, "secretKey", "a-completely-different-secret-key-0123456789");

        assertThatThrownBy(() -> authenticationService.validateToken(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("validateToken rejects a malformed token")
    void validateToken_rejectsGarbage() {
        assertThatThrownBy(() -> authenticationService.validateToken("not.a.jwt"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("register hashes the password, assigns ROLE USER and returns a token")
    void register_encodesPasswordAndReturnsToken() {
        RegisterRequest request = RegisterRequest.builder()
                .email("jan@example.com")
                .name("Jan")
                .password("plain-password")
                .build();
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded");
        when(userDetailsService.loadUserByUsername("jan@example.com")).thenReturn(userDetails);

        AuthResponse response = authenticationService.register(request);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo("encoded");
        assertThat(saved.getValue().getRole()).isEqualTo(Role.USER);

        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getEmail()).isEqualTo("jan@example.com");
        assertThat(response.getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("authenticate delegates to AuthenticationManager and loads the user")
    void authenticate_returnsUserDetailsOnSuccess() {
        when(userDetailsService.loadUserByUsername("jan@example.com")).thenReturn(userDetails);

        UserDetails result = authenticationService.authenticate("jan@example.com", "secret");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertThat(result).isSameAs(userDetails);
    }

    @Test
    @DisplayName("authenticate propagates BadCredentialsException")
    void authenticate_propagatesBadCredentials() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> authenticationService.authenticate("jan@example.com", "wrong"))
                .isInstanceOf(BadCredentialsException.class);
    }
}
