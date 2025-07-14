package com.schedula.schedulaserver.email.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "abstractapi")
@Component
@Data
public class AbstractApiProperties {
    private String apiKey;
    private String endpoint;
}
