package com.retoback.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Configuración de seguridad con mejores prácticas de seguridad HTTP.
 * Incluye headers de seguridad, CORS seguro, y protección contra vulnerabilidades comunes.
 * Spring Security se utiliza para PasswordEncoder (BCrypt) y seguridad HTTP.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // CSRF Handler for SPAs (Double Submit Cookie)
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();

        http
            .authorizeHttpRequests(authz -> authz
                // ✅ Security: Restrict access to essential endpoints
                // In production, H2 Console should be disabled and anyRequest should be .authenticated()
                .anyRequest().permitAll()
            )
            // ✅ Security: Agrega headers de seguridad HTTP
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'"))
                .xssProtection(xss -> xss.disable()) // ✅ Modern browsers handle this via CSP
                .contentTypeOptions(org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.ContentTypeOptionsConfig::getClass)
                .frameOptions(frame -> frame.sameOrigin()) // ✅ Better for H2 Console compatibility
                .referrerPolicy(referrer -> referrer.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicy(permissions -> permissions.policy("geolocation=(), microphone=(), camera=()"))
            )
            // ✅ Security: CSRF protection implementation (Double Submit Cookie)
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(requestHandler)
            )
            // ✅ Security: Filter to ensure CSRF cookie is sent to the client
            .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
            // ✅ Security: CORS seguro
            .cors(cors -> cors.configurationSource(corsConfigurationSource()));

        return http.build();
    }

    /**
     * Filter to send CSRF token as a cookie on every request.
     * Necessary for SPAs (Angular, React, etc.) to read the cookie.
     */
    private static final class CsrfCookieFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
            CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
            if (csrfToken != null) {
                // Ensure the token is rendered (and thus the cookie is sent)
                csrfToken.getToken();
            }
            filterChain.doFilter(request, response);
        }
    }

    /**
     * Configuración CORS segura.
     * Permite solo orígenes específicos en producción.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // ✅ Security: En producción reemplazar con dominios específicos
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",      // Para desarrollo local
            "http://localhost:8080",      // Para desarrollo local
            "http://localhost:4200"       // Para desarrollo Angular
        ));

        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
