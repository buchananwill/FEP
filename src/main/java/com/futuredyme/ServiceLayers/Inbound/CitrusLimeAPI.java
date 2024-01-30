package com.futuredyme.ServiceLayers.Inbound;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.InterceptingClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;

import java.util.Map;

@Configuration
public class CitrusLimeAPI {

    private static final String PAGING = "pagingParameterModel";
    private static final String CITRUS_LIME_API_URL = "https://cloudposapi.citruslime.com/api/CustomerOrder?"+ PAGING + ".pageNumber=" + "34" + "&" + PAGING + ".pageSize=" + "400";

    private static final String REQUEST_BIN = "https://entqdmne4jlgk.x.pipedream.net/CustomerOrder?";
    public static final String ACCEPT = "accept: ";
    private static final String TYPE = "application/json";
    public static final String AUTHORIZATION = "Authorization: ";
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
