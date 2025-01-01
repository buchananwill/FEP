package com.futuredyme.ServiceLayers.Utils.jwt;

import com.futuredyme.Dto.TenancyDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

public class JwtUtil {
    private static final String SECRET_KEY = System.getenv("JWT_SECRET");
    private static final String REFRESH_TOKEN_SECRET = System.getenv("REFRESH_SECRET");
    public static final SecretKey SHA_KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    public static final SecretKey SHA_REFRESH_KEY = Keys.hmacShaKeyFor(REFRESH_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8));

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

    public static Claims parseRefreshToken(String refreshToken) {
        return Jwts.parser()
                .verifyWith(SHA_REFRESH_KEY)
                .build()
                .parseSignedClaims(refreshToken)
                .getPayload();
    }

    public static String createSchemaAccessJwt(TenancyDto tenancyDto) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .subject(tenancyDto.email())
                .issuedAt(Date.from(issuedAt))
                .claim("schemaName", tenancyDto.schemaName())
                .expiration(Date.from(issuedAt.plus(1, ChronoUnit.HOURS)))
                .signWith(SHA_KEY)
                .compact();
    }

    public static String createSchemaRefreshJwt(TenancyDto tenancyDto) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .subject(tenancyDto.email())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(1, ChronoUnit.WEEKS)))
                .signWith(SHA_REFRESH_KEY)
                .compact();
    }

    public static String hashToken(String token) {
        try {
            // Get an instance of the SHA-256 MessageDigest
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Compute the hash
            byte[] hashBytes = digest.digest(token.getBytes());

            // Convert the byte array to a hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0'); // Pad with leading zero if needed
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public static void checkRefreshIsNotExpired(String refreshToken) {
        Claims claims = parseRefreshToken(refreshToken);
        if (claims.getExpiration().before(Date.from(Instant.now()))) {
            throw new IllegalArgumentException("Invalid or expired token"); // TODO: add a custom exception(s) to handle token failure scenarios
        };
    }
}
