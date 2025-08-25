package com.schedula.schedulaserver.auth.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@ConfigurationProperties(prefix = "schedula.jwt")
@Component
@Data
public class JwtProperties {
    private Duration accessTokenExp;
    private Duration refreshTokenExp;
    private String secretKey;
}
