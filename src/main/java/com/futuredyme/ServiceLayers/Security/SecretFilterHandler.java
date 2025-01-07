package com.futuredyme.ServiceLayers.Security;

import com.futuredyme.ServiceLayers.Utils.StringConventionFormatter;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class SecretFilterHandler {

    private final Predicate<String> requestUriPredicate;
    private final String headerKey;
    private final Supplier<String> secretSupplier;


    public SecretFilterHandler(String scope, Supplier<String> secretSupplier) {
        this.requestUriPredicate = str -> str.contains(scope);
        this.headerKey = scope;
        this.secretSupplier = secretSupplier;
    }

    public void filterRequest(@NotNull HttpServletRequest request) {
        if (testUri(request)) {
            String secret = getSecret(request);

            validateSecret(secret);
        }
    }

    private void validateSecret(String header) {
        if (!secretSupplier.get().equals(header)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid header");
        }
    }

    private @NotNull String getSecret(@NotNull HttpServletRequest request) {
        String authorizationHeader = request.getHeader(headerKey);

        if (authorizationHeader == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, String.format("Missing or invalid header: %s", headerKey));
        }
        return authorizationHeader;
    }

    private boolean testUri(@NotNull HttpServletRequest request) {
        return requestUriPredicate.test(request.getRequestURI());
    }
}
