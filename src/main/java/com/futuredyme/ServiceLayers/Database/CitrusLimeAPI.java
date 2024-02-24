package com.futuredyme.ServiceLayers.Database;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

@Configuration
@Profile("init-workshop")
public class CitrusLimeAPI {

    private static final String PAGING = "pagingParameterModel";
    private static final String CITRUS_LIME_API_URL = "https://cloudposapi.citruslime.com/api/CustomerOrder";

    private static final String REQUEST_BIN = "https://entqdmne4jlgk.x.pipedream.net/CustomerOrder?";
    public static final String ACCEPT = "accept";
    private static final String TYPE = "application/json";
    public static final String AUTHORIZATION = "Authorization";
    private static final String CREDENTIALS = System.getenv("CL_API_KEY");


    @Bean
    public RestClient getRestClient() {
        return RestClient.builder()
                .requestFactory(new HttpComponentsClientHttpRequestFactory())
                .messageConverters(converters -> converters.add(new MappingJackson2HttpMessageConverter()))
                .baseUrl(CITRUS_LIME_API_URL)
                .defaultHeader(AUTHORIZATION,  CREDENTIALS)
                .build();
    }


}
