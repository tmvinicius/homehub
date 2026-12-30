package br.com.tmvinicius.home.hub.infrastructure.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long expiration) {
    public JwtProperties{

        if(secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32 ){
            throw new IllegalStateException("jwt.secret ausente ou menor que 256bits");
        }

        if(expiration <= 0){
            throw new IllegalStateException("jwt.expiration deve ser positivo");
        }
    }
}
