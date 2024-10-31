package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtSchemaFilter extends OncePerRequestFilter {
    private static final String PUBLIC_SCHEMA = System.getenv("PUBLIC_SCHEMA");
    public static final String SCHEMA_NAME_CLAIM = "schemaName";

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {

        Claims claims = extractClaimsFromRequest(request);

        System.out.println(claims);
        if (claims != null) {

            String schemaName = claims.get(SCHEMA_NAME_CLAIM, String.class);
            System.out.println(schemaName);
            // Store schema in ThreadLocal
            SchemaContextHolder.setSchema(schemaName);

        } else {
            SchemaContextHolder.setSchema(PUBLIC_SCHEMA);
            logger.info(String.format("Using '%s' for unauthenticated access", PUBLIC_SCHEMA));
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Clear the ThreadLocal after request is processed
            SchemaContextHolder.clear();
        }
    }

    private Claims extractClaimsFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader("authorization");
        if (authorization != null) {
            try {
                return JwtUtil.extractClaims(authorization.split(" ")[1].trim());
            } catch (Exception e) {
                logger.info(e);
                throw new RuntimeException(e);
            }
        }
        return null;
    }

}
