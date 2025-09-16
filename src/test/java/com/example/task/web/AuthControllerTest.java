package com.example.task.web;

import com.example.task.service.AuthService;
import com.example.task.web.dto.LoginRequest;
import com.example.task.web.dto.SignupRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; // <- import for the annotation
import org.springframework.boot.test.mock.mockito.MockBean; // ok to keep even if deprecated
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)   // <— THIS annotation disables security filters (CSRF) in this test
class AuthControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @MockBean               // you can switch to @MockitoBean later if you want
    private AuthService authService;

    @Test
    void signup_returns_201_and_userId() throws Exception {
        var u = new com.example.task.domain.User(); u.setId(42L);
        when(authService.signup(any(), any(), any())).thenReturn(u);

        var req = new SignupRequest("Thushan","a@b.com","Strong#123");

        mvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(42));
    }

    @Test
    void login_returns_200_and_token() throws Exception {
        when(authService.login("a@b.com","Strong#123")).thenReturn("h.p.s");

        var req = new LoginRequest("a@b.com","Strong#123");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("h.p.s"));
    }
}

