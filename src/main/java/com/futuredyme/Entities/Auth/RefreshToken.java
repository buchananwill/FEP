package com.futuredyme.Entities.Auth;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "refresh_tokens", schema = "admin")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('refresh_tokens_id_seq'::regclass)")
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 255)
    @NotNull
    @Column(name = "token", nullable = false)
    private String token; // stored in hashed form

    @Size(max = 255)
    @NotNull
    @Column(name = "user_id", nullable = false)
    private String userId;

    @NotNull
    @ColumnDefault("false")
    @Column(name = "revoked", nullable = false)
    private Boolean revoked = false;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @NotNull
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Size(max = 255)
    @Column(name = "parent")
    private String parent; // hash of previous token (connects to "token" field)

    @Column(name = "session_id")
    private UUID sessionId;


    protected RefreshToken() {
    }

    public static class Factory {
        public static RefreshToken withRawTokenAndEmail(String token, String email) {
            RefreshToken refreshToken = createNewRefreshToken();
            refreshToken.setUserId(email);

            String hashedToken = JwtUtil.hashToken(token);
            refreshToken.setToken(hashedToken);

            return refreshToken;
        }


        public static RefreshToken withParentToken(String refreshJwt, RefreshToken parentToken) {
            RefreshToken refreshToken = createNewRefreshToken();
            refreshToken.setParent(parentToken.getToken());
            refreshToken.setUserId(parentToken.userId);
            refreshToken.setToken(JwtUtil.hashToken(refreshJwt));

            parentToken.setRevoked(true);

            return refreshToken;
        }

        private static @org.jetbrains.annotations.NotNull RefreshToken createNewRefreshToken() {
            RefreshToken refreshToken = new RefreshToken();
            setDefaultTimestamps(refreshToken);
            return refreshToken;
        }

        private static void setDefaultTimestamps(RefreshToken refreshToken) {
            refreshToken.createdAt = OffsetDateTime.now();
            refreshToken.updatedAt = OffsetDateTime.now();
        }
    }


}