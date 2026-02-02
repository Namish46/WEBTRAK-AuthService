package com.webtrak.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    private String secret = "WebtrakJwtSecretKeyForSigningTokensMustBeLongEnough256Bits";
    private long expirationMs = 86400000;
    private String issuer = "webtrak-auth";
}
