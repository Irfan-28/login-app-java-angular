package com.example.login.controller;

import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.service.CredentialStore;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final CredentialStore credentialStore;

    public AuthController(CredentialStore credentialStore) {
        this.credentialStore = credentialStore;
    }

    /**
     * Validates the submitted email/password against the text file.
     * Returns 200 on success and 401 on bad credentials.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim();
        String password = request.password();

        boolean valid = credentialStore
                .findPassword(email)
                .map(stored -> stored.equals(password))
                .orElse(false);

        if (valid) {
            return ResponseEntity.ok(LoginResponse.success(email));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LoginResponse.failure());
    }

    /** Simple liveness probe so you can confirm the API is up. */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
