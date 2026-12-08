package com.example.login.controller;

import com.example.login.config.OAuthProperties;
import com.example.login.security.JwtService;
import com.example.login.security.TokenExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class TokenController {

    private static final Logger logger = LoggerFactory.getLogger(TokenController.class);

    private final JwtService jwtService;
    private final TokenExchange tokenExchange;
    private final OAuthProperties oauthProperties;

    public TokenController(JwtService jwtService, TokenExchange tokenExchange, OAuthProperties oauthProperties) {
        this.jwtService = jwtService;
        this.tokenExchange = tokenExchange;
        this.oauthProperties = oauthProperties;
    }

    @PostMapping("/exchange")
    public ResponseEntity<Map<String, Object>> exchange(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        logger.info("[OAuth Exchange] Starting code exchange process");

        if (code == null || code.isEmpty()) {
            logger.warn("[OAuth Exchange] No code provided in request");
            return ResponseEntity.badRequest().build();
        }

        logger.info("[OAuth Exchange] Received code: {}...", code.substring(0, Math.min(20, code.length())));

        TokenExchange.ExchangeCode exchangeCode = tokenExchange.exchange(code);
        if (exchangeCode == null) {
            logger.warn("[OAuth Exchange] Code not found or expired: {}", code.substring(0, Math.min(20, code.length())));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        logger.info("[OAuth Exchange] Code valid! Email: {}", exchangeCode.email);
        logger.info("[OAuth Exchange] Generating JWT token for user: {}", exchangeCode.email);

        String token = jwtService.generateToken(exchangeCode.email, exchangeCode.name);

        logger.info("[OAuth Exchange] ✅ Token generated successfully");
        logger.info("[OAuth Exchange] TTL: {} seconds", oauthProperties.getJwt().getTtlSeconds());

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", token);
        response.put("expiresIn", oauthProperties.getJwt().getTtlSeconds());
        response.put("email", exchangeCode.email);
        response.put("name", exchangeCode.name);

        logger.info("[OAuth Exchange] Sending response to client");

        return ResponseEntity.ok(response);
    }
}
