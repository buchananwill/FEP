package com.futuredyme.ServiceLayers.V1;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

@Configuration
@Profile("init-workshop")
public class ClientAPI {

    private static final String PAGING = "pagingParameterModel";
    private static final String CLIENT_API_URL = "https://host.namespace.com/api/endPoint";

    private static final String REQUEST_BIN = "https://doNotKnowWhatFor";
    public static final String ACCEPT = "accept";
    private static final String TYPE = "application/json";
    public static final String AUTHORIZATION = "Authorization";
    private static final String CREDENTIALS = System.getenv("CLIENT_API_KEY");


    @Bean
    public RestClient getRestClient() {
        return RestClient.builder()
                .requestFactory(new HttpComponentsClientHttpRequestFactory())
                .messageConverters(converters -> converters.add(new MappingJackson2HttpMessageConverter()))
                .baseUrl(CLIENT_API_URL)
                .defaultHeader(AUTHORIZATION,  CREDENTIALS)
                .build();
    }


}
