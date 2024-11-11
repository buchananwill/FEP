package com.futuredyme.ServiceLayers.Utils.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class JwtUtil {
    private static final String SECRET_KEY = System.getenv("JWT_SECRET");
    public static final SecretKey SHA_KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public static Object decodeJWT(String jwt) {
        return Jwts.parser()
                .verifyWith(SHA_KEY)
                .build()
                .parse(jwt)
                .getPayload();

    }
    public static Claims extractClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(SHA_KEY)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();

    }
}
