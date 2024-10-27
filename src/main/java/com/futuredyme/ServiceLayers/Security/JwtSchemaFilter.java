package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtSchemaFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {

        Claims claims = extractClaimsFromRequest(request);

        System.out.println(claims);
        if (claims != null) {

            String schemaName = claims.get("schemaName", String.class);
            System.out.println(schemaName);
            // Store schema in ThreadLocal
            SchemaContextHolder.setSchema(schemaName);

        } else {
            throw HttpClientErrorException.Unauthorized.create(HttpStatusCode.valueOf(401), "claim not found", HttpHeaders.EMPTY, null, null);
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
            return JwtUtil.extractClaims(authorization.split(" ")[1].trim());
        }
        return null;
    }

}
