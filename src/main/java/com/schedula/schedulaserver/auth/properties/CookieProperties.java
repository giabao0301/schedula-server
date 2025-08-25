package com.schedula.schedulaserver.commons.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@ConfigurationProperties(prefix = "auth.cookie")
@Component
@Data
public class CookieProperties {
    private Boolean secure;
    private String path;
    private Duration removeTokenExp;
}
