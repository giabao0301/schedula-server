package com.schedula.schedulaserver.auth.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "auth.oauth2")
@Component
@Data
public class OAuth2Properties {
    private String failureRedirectUrl;
    private String successRedirectUrl;
}
