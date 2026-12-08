package com.example.login.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload sent by the login form: {"email": "...", "password": "..."}.
 */
public record LoginRequest(
        @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Password is required") String password) {
}
