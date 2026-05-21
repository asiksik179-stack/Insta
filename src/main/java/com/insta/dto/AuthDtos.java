package com.insta.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {}

    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 30)
        @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username may contain letters, numbers, dots and underscores")
        private String username;

        @NotBlank @Email
        private String email;

        @NotBlank @Size(min = 6, max = 100)
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class VerifyRequest {
        @NotBlank @Email
        private String email;

        @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Code must be 6 digits")
        private String code;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
    }

    public static class ResendRequest {
        @NotBlank @Email
        private String email;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class LoginRequest {
        @NotBlank
        private String login;

        @NotBlank
        private String password;

        public String getLogin() { return login; }
        public void setLogin(String login) { this.login = login; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private String message;
        private String token;
        private UserResponse user;

        public AuthResponse(String message, String token, UserResponse user) {
            this.message = message;
            this.token = token;
            this.user = user;
        }

        public String getMessage() { return message; }
        public String getToken() { return token; }
        public UserResponse getUser() { return user; }
    }

    public static class MessageResponse {
        private String message;

        public MessageResponse(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
    }

    public static class UserResponse {
        private Long id;
        private String username;
        private String email;
        private boolean emailVerified;

        public UserResponse(Long id, String username, String email, boolean emailVerified) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.emailVerified = emailVerified;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public boolean isEmailVerified() { return emailVerified; }
    }
}
