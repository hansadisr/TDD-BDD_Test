package com.example.task.web;

import com.example.task.domain.User;
import com.example.task.service.AuthService;
import com.example.task.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    public AuthController(AuthService service){ this.service = service; }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest req){
        User u = service.signup(req.name(), req.email(), req.password());
        return ResponseEntity.status(201).body(new AuthResponse(u.getId(), null));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req){
        String token = service.login(req.email(), req.password());
        return ResponseEntity.ok(new AuthResponse(null, token));
    }
}

