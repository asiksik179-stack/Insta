package com.insta.service;

import com.insta.dto.AuthDtos;
import com.insta.entity.User;
import com.insta.exception.ApiException;
import com.insta.repository.UserRepository;
import com.insta.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private static final int CODE_TTL_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final SecureRandom random = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDtos.MessageResponse register(AuthDtos.RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String username = request.getUsername().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already taken");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmailVerified(false);
        assignVerificationCode(user);

        userRepository.save(user);
        emailService.sendVerificationCode(email, user.getVerificationCode());

        return new AuthDtos.MessageResponse("Registration successful. Check your email for the verification code.");
    }

    @Transactional
    public AuthDtos.AuthResponse verify(AuthDtos.VerifyRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.isEmailVerified()) {
            return loginAfterVerify(user);
        }

        if (user.getVerificationCode() == null
                || user.getVerificationExpiresAt() == null
                || Instant.now().isAfter(user.getVerificationExpiresAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Verification code expired. Request a new one.");
        }

        if (!user.getVerificationCode().equals(request.getCode().trim())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid verification code");
        }

        user.setEmailVerified(true);
        user.setVerificationCode(null);
        user.setVerificationExpiresAt(null);
        userRepository.save(user);

        return loginAfterVerify(user);
    }

    @Transactional
    public AuthDtos.MessageResponse resendCode(AuthDtos.ResendRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.isEmailVerified()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email already verified");
        }

        assignVerificationCode(user);
        userRepository.save(user);
        emailService.sendVerificationCode(email, user.getVerificationCode());

        return new AuthDtos.MessageResponse("Verification code sent to your email.");
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String login = request.getLogin().trim().toLowerCase();
        User user = userRepository.findByEmail(login)
                .or(() -> userRepository.findByUsername(login))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid login or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid login or password");
        }

        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Email not verified. Enter the code from your email.");
        }

        return buildAuthResponse(user, "Login successful");
    }

    public AuthDtos.UserResponse getCurrentUser(User user) {
        return toUserResponse(user);
    }

    private AuthDtos.AuthResponse loginAfterVerify(User user) {
        return buildAuthResponse(user, "Email verified successfully");
    }

    private AuthDtos.AuthResponse buildAuthResponse(User user, String message) {
        String token = jwtService.generateToken(user.getId(), user.getUsername());
        return new AuthDtos.AuthResponse(message, token, toUserResponse(user));
    }

    private void assignVerificationCode(User user) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        user.setVerificationCode(code);
        user.setVerificationExpiresAt(Instant.now().plus(CODE_TTL_MINUTES, ChronoUnit.MINUTES));
    }

    private AuthDtos.UserResponse toUserResponse(User user) {
        return new AuthDtos.UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified()
        );
    }
}
