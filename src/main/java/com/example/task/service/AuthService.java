package com.example.task.service;

import com.example.task.domain.User;
import com.example.task.repo.UserRepository;   // <-- ADD THIS LINE
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository repo){ this.repo = repo; }

    public User signup(String name, String email, String rawPassword){
        if (repo.existsByEmail(email)) throw new IllegalArgumentException("Email already registered");
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPassword(encoder.encode(rawPassword));
        return repo.save(u);
    }

    public String login(String email, String rawPassword){
        User u = repo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!encoder.matches(rawPassword, u.getPassword())) throw new IllegalArgumentException("Invalid credentials");
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("demo".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(email.getBytes(StandardCharsets.UTF_8));
        String sig = UUID.randomUUID().toString().replace("-", "");
        return header + "." + payload + "." + sig;
    }
}
