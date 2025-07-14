package com.schedula.schedulaserver.commons.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "problem")
@Data
public class ProblemProperties {
    private String baseUrl;
}
