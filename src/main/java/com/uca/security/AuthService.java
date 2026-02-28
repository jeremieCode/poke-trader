package com.uca.security;

import com.uca.core.UserCore;
import com.uca.entity.UserEntity;
import com.uca.exceptions.ServiceException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Key;
import java.util.*;

public class AuthService {

    private static final Path SECRET_FILE = Paths.get(System.getProperty("user.home"), ".pokemon_jwt_secret");

    private static Key cachedKey = null;

    private static synchronized Key getKey() {
        if (cachedKey != null) {
            return cachedKey;
        }

        String secret = null;

        String envSecret = System.getenv("JWT_SECRET");
        if (envSecret != null && !envSecret.isEmpty()
                && envSecret.getBytes(StandardCharsets.UTF_8).length >= 64) {
            secret = envSecret;
        }

        if (secret == null && Files.exists(SECRET_FILE)) {
            try {
                String fileSecret = Files.readString(SECRET_FILE).trim();
                if (fileSecret.getBytes(StandardCharsets.UTF_8).length >= 64) {
                    secret = fileSecret;
                }
            } catch (IOException e) {
                // Fall through to generate a new secret
            }
        }

        if (secret == null) {
            secret = UUID.randomUUID().toString().replace("-", "")
                    + UUID.randomUUID().toString().replace("-", "")
                    + UUID.randomUUID().toString().replace("-", "");
            try {
                Files.writeString(SECRET_FILE, secret);
            } catch (IOException e) {
                // Secret won't persist across restarts: acceptable fallback
            }
        }

        cachedKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return cachedKey;
    }

    public static UserEntity introspect(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            UserEntity entity = new UserEntity();
            entity.setIdentifier(claims.get("emitter", String.class));
            entity.setId(claims.get("uuid", Integer.class));
            return entity;
        } catch (Exception e) {
            return null;
        }
    }

    public static String login(UserEntity entity) throws IllegalArgumentException {
        if (entity.getIdentifier() == null || entity.getIdentifier().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (entity.getPassword() == null || entity.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        UserEntity user;
        try {
            user = UserCore.getByIdentifier(entity.getIdentifier(), true);
        } catch (ServiceException e) {
            throw new IllegalArgumentException("This user does not exist.");
        }

        if (!BCrypt.checkpw(entity.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Incorrect password.");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("uuid", user.getId());
        claims.put("emitter", user.getIdentifier());

        return Jwts.builder()
                .setClaims(claims)
                .setId(UUID.randomUUID().toString())
                .setSubject(user.getIdentifier())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24))
                .signWith(getKey(), SignatureAlgorithm.HS512)
                .compact();
    }
}
