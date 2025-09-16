package com.example.task.service;

import com.example.task.domain.User;
import com.example.task.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository repo;
    private AuthService service;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(UserRepository.class);
        service = new AuthService(repo); // uses real BCrypt
    }

    @Test
    void signup_hashes_password_and_returns_id() {
        when(repo.existsByEmail("a@b.com")).thenReturn(false);
        when(repo.save(any())).thenAnswer(inv -> { var u = (User) inv.getArgument(0); u.setId(1L); return u; });

        User u = service.signup("Thushan","a@b.com","Strong#123");

        assertThat(u.getId()).isNotNull();
        assertThat(u.getPassword()).startsWith("$2a$"); // BCrypt marker
        assertThat(u.getPassword()).isNotEqualTo("Strong#123");
    }

    @Test
    void login_returns_token_on_valid_credentials() {
        var enc = new BCryptPasswordEncoder();
        var stored = new User();
        stored.setId(1L); stored.setEmail("a@b.com"); stored.setPassword(enc.encode("Strong#123"));
        when(repo.findByEmail("a@b.com")).thenReturn(Optional.of(stored));

        String token = service.login("a@b.com","Strong#123");

        assertThat(token).isNotBlank();
        assertThat(token).contains("."); // demo token format
    }

    @Test
    void signup_throws_when_email_taken() {
        when(repo.existsByEmail("taken@b.com")).thenReturn(true);

        assertThatThrownBy(() -> service.signup("X","taken@b.com","pw"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already registered");

        verify(repo, never()).save(any());
    }

    @Test
    void login_throws_on_wrong_password() {
        var enc = new BCryptPasswordEncoder();
        var stored = new User();
        stored.setId(1L);
        stored.setEmail("a@b.com");
        stored.setPassword(enc.encode("Strong#123"));
        when(repo.findByEmail("a@b.com")).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> service.login("a@b.com","bad"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid credentials");
    }

}

