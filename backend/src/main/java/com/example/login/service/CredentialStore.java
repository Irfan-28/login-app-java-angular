package com.example.login.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Loads credentials from a plain text file.
 *
 * <p>File format — one entry per line, {@code email:password}:
 * <pre>
 *   # comments and blank lines are ignored
 *   admin@example.com:admin@123
 *   john.doe@example.com:john@123
 * </pre>
 *
 * <p>The file is re-read on every login, so you can add or change a
 * credential and see the effect without restarting the server. If the file
 * is not found on disk it falls back to the copy packaged on the classpath.
 */
@Service
public class CredentialStore {

    private static final Logger log = LoggerFactory.getLogger(CredentialStore.class);

    /** Path configured in application.properties; relative to the working directory. */
    @Value("${credentials.file:credentials.txt}")
    private String credentialsFilePath;

    @PostConstruct
    void logLoadedCredentials() {
        Map<String, String> entries = loadEntries();
        if (entries.isEmpty()) {
            log.error("No credentials could be loaded. Checked file '{}' and the classpath.",
                    credentialsFilePath);
        } else {
            log.info("Loaded {} credential(s) from '{}'.", entries.size(), credentialsFilePath);
        }
    }

    /**
     * Looks up the stored password for an email address.
     *
     * @return the password, or empty when the email is unknown
     */
    public Optional<String> findPassword(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String target = email.trim();
        return loadEntries()
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(target))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    private Map<String, String> loadEntries() {
        Map<String, String> entries = new LinkedHashMap<>();

        for (String rawLine : readLines()) {
            String line = stripBom(rawLine).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            // Split on the FIRST ':' so passwords may contain colons.
            int separator = line.indexOf(':');
            if (separator <= 0 || separator == line.length() - 1) {
                log.warn("Ignoring malformed credentials line: '{}'", line);
                continue;
            }

            String email = line.substring(0, separator).trim();
            String password = line.substring(separator + 1).trim();
            entries.put(email, password);
        }
        return entries;
    }

    /**
     * Editors sometimes save the file as UTF-8 <em>with BOM</em>. Without this,
     * the first line would start with an invisible character and its email would
     * never match.
     */
    private static String stripBom(String line) {
        return (line != null && !line.isEmpty() && line.charAt(0) == '\uFEFF')
                ? line.substring(1)
                : line;
    }

    private List<String> readLines() {
        Path path = Paths.get(credentialsFilePath);
        if (Files.isRegularFile(path)) {
            try {
                return Files.readAllLines(path, StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("Failed to read credentials file '{}'", path, e);
                return List.of();
            }
        }

        // Fallback: the copy bundled in src/main/resources.
        String resourceName = Paths.get(credentialsFilePath).getFileName().toString();
        try (InputStream in = new ClassPathResource(resourceName).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .toList();
        } catch (IOException e) {
            log.error("Credentials file '{}' not found on disk or classpath.", credentialsFilePath, e);
            return List.of();
        }
    }
}
