package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;

@Component
public class CreateSchemaFilter extends OncePerRequestFilter {
    private static final String CREATE_SCHEMA_KEY = System.getenv("CREATE_SCHEMA_KEY");

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {
        if (request.getRequestURI().contains("createSchema")) {
            String authorizationHeader = request.getHeader("create-schema-key");

            if (authorizationHeader == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid create schema key header");
            }

            if (!CREATE_SCHEMA_KEY.equals(authorizationHeader)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid token");
            }
        }

        filterChain.doFilter(request, response);

    }


}
