package com.futuredyme.ServiceLayers.Security;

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

@Component
public class RetrieveSchemaFilter extends OncePerRequestFilter {
    private static final String RETRIEVE_SCHEMA_KEY = System.getenv("RETRIEVE_SCHEMA_KEY");

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {
        if (request.getRequestURI().contains("generateJwt")) {
            String authorizationHeader = request.getHeader("retrieve-schema-key");

            if (authorizationHeader == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid retrieve schema key header");
            }

            if (!RETRIEVE_SCHEMA_KEY.equals(authorizationHeader)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid token");
            }
        }

        filterChain.doFilter(request, response);

    }


}
