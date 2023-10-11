//package com.futuredyme.REST.Security;
//
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.ProviderManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.stereotype.Component;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import javax.crypto.spec.SecretKeySpec;
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.util.Date;
//
//@Service
//public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
//
//    ProviderManager providerManager = new ProviderManager();
//
//
//    @Autowired
//    private AuthenticationManager authenticationManager;
//
//    private static final long EXPIRATION_TIME = 3_600_000;
//
//    private static final String SECRET = System.getenv("JWT_SECRET");
//    private static final SecretKey key = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
//    private static final String HEADER_STRING = "Authorization";
//    private static final String TOKEN_PREFIX = "Bearer ";
//
//
//    @Override
//    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) {
//        // Extract credentials from the request, attempt to authenticate, and generate a JWT
//        try {
//            // 1. Extract credentials from the request
//            UserCredentials userCredentials = new ObjectMapper().readValue(request.getInputStream(), UserCredentials.class);
//
//            // 2. Authenticate
//            UsernamePasswordAuthenticationToken authenticationToken =
//                    new UsernamePasswordAuthenticationToken(userCredentials.getUsername(), userCredentials.getPassword());
//
//            return authenticationManager.authenticate(authenticationToken);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) {
//        // Set the JWT in the response header upon successful authentication
//
//        String token = Jwts.builder()
//                .setSubject(((User) authResult.getPrincipal()).getUsername())
//                // additional claims/attributes if necessary
//                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
//                .signWith(key)
//                .compact();
//
//        response.addHeader(HEADER_STRING, TOKEN_PREFIX + token);
//    }
//}
