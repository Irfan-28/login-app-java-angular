package com.example.login.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenExchange {

    private static final long EXCHANGE_CODE_TTL_MS = 60_000; // 60 seconds
    private final Map<String, ExchangeCode> codes = new ConcurrentHashMap<>();

    public static class ExchangeCode {
        public final String email;
        public final String name;
        public final long expiresAt;

        public ExchangeCode(String email, String name) {
            this.email = email;
            this.name = name;
            this.expiresAt = System.currentTimeMillis() + EXCHANGE_CODE_TTL_MS;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    public String generateExchangeCode(String email, String name) {
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        codes.put(code, new ExchangeCode(email, name));
        return code;
    }

    public ExchangeCode exchange(String code) {
        ExchangeCode exchangeCode = codes.get(code);
        if (exchangeCode == null) {
            return null;
        }
        if (exchangeCode.isExpired()) {
            codes.remove(code);
            return null;
        }
        codes.remove(code);
        return exchangeCode;
    }
}
