package com.schedula.schedulaserver.auth.config;

import com.schedula.schedulaserver.email.properties.AbstractApiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

   private final AbstractApiProperties abstractApiProperties;

    @Bean
    public WebClient abstractApiWebClient() {
        return WebClient.builder()
                .baseUrl(abstractApiProperties.getEndpoint())
                .build();
    }
}
