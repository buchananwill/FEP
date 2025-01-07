package com.futuredyme.ServiceLayers.V2.Controllers.SendGrid;

import com.futuredyme.Utils.EnvironmentVariables;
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
import java.util.function.Supplier;

@Component
public class EmailHookAuthorization extends OncePerRequestFilter {

    private static final Supplier<String> expectedSecretKey = EnvironmentVariables::getEmailHookSecretKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/api/v2/send")) {
            String authorizationHeader = request.getHeader("Authorization");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
            }

            String token = authorizationHeader.substring(7); // Remove "Bearer "
            if (!expectedSecretKey.equals(token)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid token");
            }
        }


        filterChain.doFilter(request, response);

    }


}
