
package com.fleetops.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
                .csrfTokenRequestHandler(
                    new SpaCsrfTokenRequestHandler()
                )
            )
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/auth/login", "/api/auth/csrf").permitAll()
                .requestMatchers("/api/auth/me", "/api/auth/logout").authenticated()
                .requestMatchers("/api/auth/**").denyAll()
                .requestMatchers(HttpMethod.GET, "/api/customers/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .requestMatchers("/api/customers/**")
                    .hasRole("ADMIN")

                .requestMatchers("/api/orders/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .requestMatchers("/api/deliveries/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .requestMatchers("/api/drivers/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .requestMatchers("/api/vehicles/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .requestMatchers("/api/incidents/**")
                    .hasAnyRole("ADMIN", "LOGISTICS_MANAGER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, exception) ->
                        response.sendError(HttpStatus.UNAUTHORIZED.value()))
            )
            .addFilterAfter(
                new CsrfCookieFilter(),
                UsernamePasswordAuthenticationFilter.class
);
        return http.build();
    }
}
