package com.schedula.schedulaserver.auth.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@ConfigurationProperties(prefix = "jwt")
@Component
@Data
public class JwtProperties {
    private Duration tokenExp;
    private Duration refreshTokenExp;
    private String secretKey;
}
