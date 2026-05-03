package com.subtrack.config;

import com.subtrack.common.security.CurrentUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtTokenService {
    private final JwtProperties properties;
    private final SecretKey key;

    public JwtTokenService(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(CurrentUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(String.valueOf(user.id()))
            .claim("username", user.username())
            .claim("nickname", user.nickname())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(properties.expirationMinutes() * 60)))
            .signWith(key)
            .compact();
    }

    public CurrentUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new CurrentUser(Long.valueOf(claims.getSubject()), claims.get("username", String.class), claims.get("nickname", String.class));
    }
}
