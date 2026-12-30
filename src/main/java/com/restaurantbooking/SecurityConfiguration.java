package com.restaurantbooking;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

/** Staff endpoints need the staff account. Customers book without one. */
@Configuration
@SecurityScheme(name = SecurityConfiguration.STAFF_LOGIN, type = SecuritySchemeType.HTTP, scheme = "basic")
public class SecurityConfiguration {

    /** Swagger UI shows a padlock on the endpoints that carry this name. */
    public static final String STAFF_LOGIN = "staff";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationEntryPoint unauthorized) {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/api/admin/**").authenticated()
                        .anyRequest().permitAll())
                .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized))
                // Every request carries its credentials, so the server remembers nobody.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CSRF abuses credentials that the browser sends by itself, such as cookies. There are none here.
                .csrf(csrf -> csrf.disable())
                .build();
    }

    /** Security runs before the controllers. This sends its errors to ApiExceptionHandler, like all the others. */
    @Bean
    AuthenticationEntryPoint unauthorized(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        return (request, response, exception) -> resolver.resolveException(request, response, null, exception);
    }
}
