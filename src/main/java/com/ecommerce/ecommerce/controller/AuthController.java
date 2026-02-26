package com.ecommerce.ecommerce.controller;

import com.ecommerce.ecommerce.dto.auth.LoginRequest;
import com.ecommerce.ecommerce.dto.auth.RegisterRequest;
import com.ecommerce.ecommerce.dto.response.AuthResponse;
import com.ecommerce.ecommerce.model.User;
import com.ecommerce.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return "User registered successfully with email: " + user.getEmail();
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return new AuthResponse(token);
    }
}
