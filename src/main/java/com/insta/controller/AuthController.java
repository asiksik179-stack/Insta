package com.insta.controller;

import com.insta.dto.AuthDtos;
import com.insta.entity.User;
import com.insta.service.AuthService;
import javax.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthDtos.MessageResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/verify")
    public AuthDtos.AuthResponse verify(@Valid @RequestBody AuthDtos.VerifyRequest request) {
        return authService.verify(request);
    }

    @PostMapping("/resend-code")
    public AuthDtos.MessageResponse resend(@Valid @RequestBody AuthDtos.ResendRequest request) {
        return authService.resendCode(request);
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AuthDtos.UserResponse me(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new com.insta.exception.ApiException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return authService.getCurrentUser(user);
    }
}
