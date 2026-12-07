package edu.birzeit.encs5150.lostfound.api.admin;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import edu.birzeit.encs5150.lostfound.api.common.ApiException;

/**
 * The one admin account. Its email and password come from server/.env, so the real
 * password is never committed. Logging in returns a token that admin requests send as
 * "Authorization: Bearer <token>". Tokens live in memory and end when the server restarts.
 */
@RestController
public class AdminAuth {

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    private final String email;
    private final String password;
    private final Set<String> tokens = ConcurrentHashMap.newKeySet();

    public AdminAuth(@Value("${lostfound.admin.email}") String email,
                     @Value("${lostfound.admin.password}") String password) {
        this.email = email;
        this.password = password;
    }

    @PostMapping("/api/admin/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        if (!request.email().equalsIgnoreCase(email) || !request.password().equals(password)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        String token = UUID.randomUUID().toString();
        tokens.add(token);
        return Map.of("token", token, "role", "ADMIN");
    }

    /** Call at the top of every admin-only endpoint. */
    public void require(String authorizationHeader) {
        String prefix = "Bearer ";
        if (authorizationHeader == null || !authorizationHeader.startsWith(prefix)
                || !tokens.contains(authorizationHeader.substring(prefix.length()))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Admin login required");
        }
    }
}
