package com.futuredyme.ServiceLayers.Config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.ServiceLayers.Utils.MicrosoftGraph.MicrosoftGraphModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        // Register the MicrosoftGraphModule, which will handle serialization
        objectMapper.registerModule(new MicrosoftGraphModule());
        return objectMapper;
    }
}
