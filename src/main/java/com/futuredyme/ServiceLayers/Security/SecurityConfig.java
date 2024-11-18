package com.futuredyme.ServiceLayers.Security;


import com.futuredyme.ServiceLayers.V2.Controllers.SendGrid.EmailHookAuthorization;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtSchemaFilter jwtSchemaFilter;

    private final EmailHookAuthorization emailHookAuthorization;

    public SecurityConfig(JwtSchemaFilter customRequestFilter, EmailHookAuthorization emailHookAuthorization) {
        this.jwtSchemaFilter = customRequestFilter;
        this.emailHookAuthorization = emailHookAuthorization;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().permitAll())
                // Add the custom filter before another filter, e.g., UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtSchemaFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(emailHookAuthorization, UsernamePasswordAuthenticationFilter.class);

        http.csrf(AbstractHttpConfigurer::disable);


        return http.build();
    }
}
