package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import com.futuredyme.Utils.EnvironmentVariables;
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
    public static final String SCHEMA_NAME_CLAIM = "schemaName";

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {

        // TODO add other excluded end points e.g. generating initial tokens?
        if (!request.getRequestURI().contains("/tenancy/refresh")) {
            Optional<Claims> optionalClaims = extractClaimsFromRequest(request);

            optionalClaims.map(claims -> claims.get(SCHEMA_NAME_CLAIM, String.class))
                    .ifPresentOrElse(
                            (schemaName) -> {
                                logger.info(String.format("Using '%s' for authenticated access", schemaName));
                                SchemaContextHolder.setSchema(schemaName);
                            },
                            () -> {
                                SchemaContextHolder.setSchema(EnvironmentVariables.getPublicSchemaName());
                                logger.info(String.format("Using '%s' for unauthenticated access", EnvironmentVariables.getPublicSchemaName()));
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
                return Optional.of(JwtUtil.extractAccessClaims(authorization.split(" ")[1].trim()));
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
