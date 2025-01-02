package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class JwtSchemaFilter extends OncePerRequestFilter {
    private static final String PUBLIC_SCHEMA = System.getenv("PUBLIC_SCHEMA");
    public static final String SCHEMA_NAME_CLAIM = "schemaName";

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {

        if (!request.getRequestURI().contains("/tenancy/refresh")) {
            Optional<Claims> optionalClaims = extractClaimsFromRequest(request);

            optionalClaims.map(claims -> claims.get(SCHEMA_NAME_CLAIM, String.class))
                    .ifPresentOrElse(
                            (schemaName) -> {
                                System.out.println(schemaName);
                                SchemaContextHolder.setSchema(schemaName);
                            },
                            () -> {
                                SchemaContextHolder.setSchema(PUBLIC_SCHEMA);
                                logger.info(String.format("Using '%s' for unauthenticated access", PUBLIC_SCHEMA));
                            });
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            // Clear the ThreadLocal after request is processed
            SchemaContextHolder.clear();
        }
    }

    private Optional<Claims> extractClaimsFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("authorization");
        if (authorization != null) {
            try {
                return Optional.of(JwtUtil.extractClaims(authorization.split(" ")[1].trim()));
            } catch (Exception e) {
                if (e instanceof MalformedJwtException) {
                    logger.info(e);
                } else {
                    throw new RuntimeException(e);
                }
            }
        }
        return Optional.empty();
    }

}
