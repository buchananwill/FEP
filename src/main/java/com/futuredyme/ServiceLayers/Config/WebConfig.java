package com.futuredyme.ServiceLayers.Config;
import com.futuredyme.ServiceLayers.Security.CreateSchemaFilter;
import com.futuredyme.ServiceLayers.Security.JwtSchemaFilter;
import com.futuredyme.ServiceLayers.Security.RetrieveSchemaFilter;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.SendGrid.EmailHookAuthorization;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@Profile("update-workshop, update-academic, init")
public class WebConfig implements WebMvcConfigurer {

    @Value("${cors.allowedOrigins}")
    private String[] allowedOrigins;

    public WebConfig() {

    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "HEAD");
    }

    @Bean
    public FilterRegistrationBean<JwtSchemaFilter> jwtSchemaFilterFilterRegistrationBean() {
        FilterRegistrationBean<JwtSchemaFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new JwtSchemaFilter());
        registrationBean.setOrder(1);  // Set the order if required
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<CreateSchemaFilter> createSchemaFilterRegistrationBean() {
        FilterRegistrationBean<CreateSchemaFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new CreateSchemaFilter());
        registrationBean.setOrder(1);  // Set the order if required
        return registrationBean;
    }
    @Bean
    public FilterRegistrationBean<RetrieveSchemaFilter> retrieveSchemaFilterRegistrationBean() {
        FilterRegistrationBean<RetrieveSchemaFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RetrieveSchemaFilter());
        registrationBean.setOrder(1);  // Set the order if required
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<EmailHookAuthorization> sendGridAuthorizationFilterRegistrationBean() {
        FilterRegistrationBean<EmailHookAuthorization> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new EmailHookAuthorization());
        registrationBean.setOrder(2);

        // Specify the URL patterns for the controllers
        registrationBean.addUrlPatterns(ApiV2.API_V_2 +"/send/*");

        return registrationBean;
    }

}
