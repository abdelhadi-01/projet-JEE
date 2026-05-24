package org.example.transportapp.controller;

import org.example.transportapp.dto.LoginRequest;
import org.example.transportapp.dto.LoginResponse;
import org.example.transportapp.dto.RegisterRequest;
import org.example.transportapp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public LoginResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/health")
    public String health() {
        return "Transport App API is running!";
    }
}