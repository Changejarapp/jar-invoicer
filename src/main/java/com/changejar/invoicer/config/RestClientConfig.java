package com.changejar.invoicer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${invoice.pdf-service.url}")
    private String pdfServiceUrl;

    @Bean
    public RestClient pdfRestClient() {
        return RestClient.builder()
                .baseUrl(pdfServiceUrl)
                .build();
    }
}
