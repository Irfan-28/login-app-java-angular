package com.example.login.dto;

/**
 * Response returned to the UI. {@code success} drives the green card,
 * {@code message} is shown verbatim to the user.
 */
public record LoginResponse(boolean success, String message, String email) {

    public static LoginResponse success(String email) {
        return new LoginResponse(true, "Login successful", email);
    }

    public static LoginResponse failure() {
        return new LoginResponse(false, "Invalid email or password", null);
    }
}
