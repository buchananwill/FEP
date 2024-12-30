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
    private final RetrieveSchemaFilter retrieveSchemaFilter;
    private final CreateSchemaFilter createSchemaFilter;

    private final EmailHookAuthorization emailHookAuthorization;

    public SecurityConfig(
            JwtSchemaFilter customRequestFilter,
            RetrieveSchemaFilter retrieveSchemaFilter, CreateSchemaFilter createSchemaFilter,
            EmailHookAuthorization emailHookAuthorization) {
        this.jwtSchemaFilter = customRequestFilter;
        this.retrieveSchemaFilter = retrieveSchemaFilter;
        this.createSchemaFilter = createSchemaFilter;
        this.emailHookAuthorization = emailHookAuthorization;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().permitAll())
                // Add the custom filter before another filter, e.g., UsernamePasswordAuthenticationFilter
                .addFilterBefore(createSchemaFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(retrieveSchemaFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtSchemaFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(emailHookAuthorization, UsernamePasswordAuthenticationFilter.class);

        http.csrf(AbstractHttpConfigurer::disable);


        return http.build();
    }
}
