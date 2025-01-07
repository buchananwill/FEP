package com.futuredyme.ServiceLayers.Security;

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

@Component
public class RetrieveSchemaFilter extends OncePerRequestFilter {
    private final SecretFilterHandler secretFilterHandler = new SecretFilterHandler("retrieve-schema", EnvironmentVariables::getRetrieveSchemaSecret);

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
            throws ServletException, IOException {
        secretFilterHandler.filterRequest(request);

        filterChain.doFilter(request, response);

    }


}
