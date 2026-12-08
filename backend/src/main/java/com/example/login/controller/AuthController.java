package com.example.login.controller;

import com.example.login.config.OAuthProperties;
import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.service.CredentialStore;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final CredentialStore credentialStore;
    private final OAuthProperties oauthProperties;

    public AuthController(CredentialStore credentialStore, OAuthProperties oauthProperties) {
        this.credentialStore = credentialStore;
        this.oauthProperties = oauthProperties;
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

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMe(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("authenticated", true);

        if (authentication.getPrincipal() instanceof OAuth2User oAuth2User) {
            response.put("email", oAuth2User.getAttribute("email"));
            response.put("name", oAuth2User.getAttribute("name"));
            response.put("provider", "google");
        } else {
            response.put("email", authentication.getName());
            response.put("name", authentication.getName());
            response.put("provider", "local");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/oauth/config")
    public ResponseEntity<Map<String, Object>> oauthConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("enabled", oauthProperties.isEnabled());
        config.put("buttonLabel", oauthProperties.getButtonLabel());
        config.put("sessionStrategy", oauthProperties.getSession().getStrategy());
        return ResponseEntity.ok(config);
    }
}
