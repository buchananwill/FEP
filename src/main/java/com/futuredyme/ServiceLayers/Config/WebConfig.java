package com.futuredyme.ServiceLayers.Config;
import com.futuredyme.ServiceLayers.Security.JwtSchemaFilter;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.SendGrid.SendGridAuthorization;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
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
    public OncePerRequestFilter jwtSchemaFilter() {
        return new JwtSchemaFilter();
    }

    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> jwtSchemaFilterFilterRegistrationBean() {
        System.out.println("getting bean for filter");
        FilterRegistrationBean<OncePerRequestFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(this.jwtSchemaFilter());
        registrationBean.setOrder(1);  // Set the order if required
        return registrationBean;
    }

//    @Bean
//    public FilterRegistrationBean<SendGridAuthorization> sendGridAuthorizationFilterRegistrationBean() {
//        FilterRegistrationBean<SendGridAuthorization> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(new SendGridAuthorization());
//        registrationBean.setOrder(2);
//
//        // Specify the URL patterns for the controllers
//        registrationBean.addUrlPatterns(ApiV2.API_V_2 +"/send/**");
//
//        return registrationBean;
//    }

}
