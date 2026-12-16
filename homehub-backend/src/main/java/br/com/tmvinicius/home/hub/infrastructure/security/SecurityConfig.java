package br.com.tmvinicius.home.hub.infrastructure.security;

import br.com.tmvinicius.home.hub.domain.port.out.auth.LoginAttemptLimiter;
import br.com.tmvinicius.home.hub.domain.port.out.auth.PasswordEncoder;
import br.com.tmvinicius.home.hub.domain.port.out.auth.RefreshTokenGenerator;
import br.com.tmvinicius.home.hub.domain.port.out.auth.TokenProvider;
import br.com.tmvinicius.home.hub.infrastructure.security.filter.JwtFilter;
import br.com.tmvinicius.home.hub.infrastructure.security.handler.RestAccessDeniedHandler;
import br.com.tmvinicius.home.hub.infrastructure.security.handler.RestAuthenticationEntryPoint;
import br.com.tmvinicius.home.hub.infrastructure.security.jwt.JwtProperties;
import br.com.tmvinicius.home.hub.infrastructure.security.jwt.JwtTokenAdapter;
import br.com.tmvinicius.home.hub.infrastructure.security.jwt.RefreshTokenAdapter;
import br.com.tmvinicius.home.hub.infrastructure.security.jwt.RefreshTokenProperties;
import br.com.tmvinicius.home.hub.infrastructure.security.password.BCryptPasswordAdapter;
import br.com.tmvinicius.home.hub.infrastructure.security.password.BCryptProperties;
import br.com.tmvinicius.home.hub.infrastructure.security.ratelimit.InMemoryLoginAttemptLimiter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.time.Clock;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, BCryptProperties.class})
public class SecurityConfig {

    @Bean
    public TokenProvider tokenProvider(JwtProperties properties){
        return new JwtTokenAdapter(properties);
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder(BCryptProperties bCryptProperties){
        return new BCryptPasswordEncoder(bCryptProperties.strength());
    }

    @Bean
    public PasswordEncoder passwordEncoder(BCryptPasswordEncoder encoder){
        return new BCryptPasswordAdapter(encoder);
    }

    @Bean
    public JwtFilter jwtFilter(TokenProvider tokenProvider){
        return  new JwtFilter(tokenProvider);
    }

    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {
        FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(jwtFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public RefreshTokenGenerator refreshTokenGenerator(RefreshTokenProperties properties){
        return new RefreshTokenAdapter(properties);
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint(){
        return new RestAuthenticationEntryPoint();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler(){
        return new RestAccessDeniedHandler();
    }

    @Bean
    public LoginAttemptLimiter loginAttemptLimiter() {
        return new InMemoryLoginAttemptLimiter(5, Duration.ofMinutes(15), Clock.systemUTC());
    }

}
