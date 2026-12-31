package dev.damda.global.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ProblemDetailSecurityHandler securityHandler) {
        http.authorizeHttpRequests(auth -> auth.requestMatchers(
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/error",
                        "/v3/api-docs.yaml",
                        "/actuator/health/**",
                        "/actuator/prometheus")
                .permitAll()
                .requestMatchers("/api/*/admin/**")
                .hasRole("ADMIN")
                .requestMatchers("/api/*/studio/**")
                .hasRole("CREATOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/templates/**")
                .permitAll()
                .requestMatchers(HttpMethod.HEAD, "/api/v1/templates/**")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/templates/*/downloads")
                .permitAll()
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/signup/codes",
                        "/api/v1/signup/verifications",
                        "/api/v1/members",
                        "/api/v1/password-resets")
                .permitAll()
                .anyRequest()
                .authenticated());

        http.exceptionHandling(e -> e.authenticationEntryPoint(securityHandler).accessDeniedHandler(securityHandler));

        // 토큰은 XSRF-TOKEN 쿠키로 주고, 돌려받을 때는 X-XSRF-TOKEN 머리글 (ADR-0007 3-2)
        http.csrf(CsrfConfigurer::spa);

        // 로그인 뒤 돌아갈 주소를 세션에 적지 않는다. 방문자에게 세션을 만들지 않는다 (요구사항 N-5)
        http.requestCache(requestCache -> requestCache.requestCache(new NullRequestCache()));

        return http.build();
    }
}
