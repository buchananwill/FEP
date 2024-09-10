package com.futuredyme.ServiceLayers.Config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.ServiceLayers.Utils.MicrosoftGraph.MicrosoftGraphModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        // Use the builder to retain default configurations
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();
        // Register the custom MicrosoftGraphModule
        objectMapper.registerModule(new MicrosoftGraphModule());
        return objectMapper;
    }
}
