package com.futuredyme.ServiceLayers.Utils.jwt;

import com.futuredyme.Dto.TenancyDto;
import com.futuredyme.Utils.EnvironmentVariables;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.jetbrains.annotations.NotNull;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

public class JwtUtil {

    public static Object decodeJWT(String jwt) {
        return Jwts.parser()
                .verifyWith(getShaKey())
                .build()
                .parse(jwt)
                .getPayload();

    }

    public static Claims extractAccessClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(getShaKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    public static Claims parseRefreshToken(String refreshToken) {
        return Jwts.parser()
                .verifyWith(getShaRefreshKey())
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
                .signWith(getShaKey())
                .compact();
    }

    public static String createSchemaRefreshJwt(TenancyDto tenancyDto) {
        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .subject(tenancyDto.email())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(7, ChronoUnit.DAYS)))
                .signWith(getShaRefreshKey())
                .compact();
    }

    private static SecretKey getShaKey() {
        return getHmacShaKeyFor(EnvironmentVariables.getSecretKey());
    }

    private static SecretKey getShaRefreshKey() {
        return getHmacShaKeyFor(EnvironmentVariables.getRefreshKey());
    }

    private static @NotNull SecretKey getHmacShaKeyFor(String secretKey) {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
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
