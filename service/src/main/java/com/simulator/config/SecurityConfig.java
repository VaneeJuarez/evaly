package com.simulator.config;

import com.simulator.auth.security.CookieBearerTokenResolver;
import com.simulator.auth.security.JwtService;
import com.simulator.auth.security.OriginValidationFilter;
import com.simulator.common.web.JsonErrorWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfFilter;

/**
 * Cadena de seguridad stateless:
 * <ol>
 *   <li>{@link OriginValidationFilter}: rechaza solicitudes modificadoras desde orígenes no permitidos.</li>
 *   <li>CSRF con token sincronizado: cookie HttpOnly {@code EVALY_XSRF} + encabezado {@code X-XSRF-TOKEN}.
 *       El frontend obtiene el token desde {@code GET /api/auth/csrf}.</li>
 *   <li>OAuth2 Resource Server: valida el JWT que llega en la cookie {@code EVALY_AUTH}.</li>
 * </ol>
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityProperties properties,
            CookieCsrfTokenRepository csrfTokenRepository) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable) // el logout lo maneja AuthController
                .requestCache(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository))
                .addFilterBefore(new OriginValidationFilter(properties.allowedOrigins()), CsrfFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/logout")
                        .permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/attempts/**").hasRole("STUDENT")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(new CookieBearerTokenResolver(properties.cookie().name()))
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler()));
        return http.build();
    }

    /**
     * Repositorio del token CSRF. La cookie es HttpOnly y usa el mismo Path que la cookie de sesión,
     * de modo que TEST y PROD no comparten token. El valor se entrega al frontend por GET /api/auth/csrf.
     */
    @Bean
    CookieCsrfTokenRepository csrfTokenRepository(SecurityProperties properties) {
        CookieCsrfTokenRepository repository = new CookieCsrfTokenRepository();
        repository.setCookieName(properties.csrf().cookieName());
        repository.setHeaderName(properties.csrf().headerName());
        repository.setCookiePath(properties.cookie().path());
        repository.setCookieCustomizer(cookie -> cookie
                .httpOnly(true)
                .secure(properties.cookie().secure())
                .sameSite(properties.cookie().sameSite()));
        return repository;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // bcrypt por defecto
    }

    private static JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(JwtService.ROLE_CLAIM);
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    private static AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, exception) -> JsonErrorWriter.write(response, HttpStatus.UNAUTHORIZED,
                "UNAUTHENTICATED", "Inicia sesión para continuar.");
    }

    private static AccessDeniedHandler accessDeniedHandler() {
        return (request, response, exception) -> {
            if (exception instanceof CsrfException) {
                JsonErrorWriter.write(response, HttpStatus.FORBIDDEN, "CSRF_INVALID",
                        "Token CSRF ausente o inválido.");
            } else {
                JsonErrorWriter.write(response, HttpStatus.FORBIDDEN, "ACCESS_DENIED",
                        "No tienes permiso para realizar esta acción.");
            }
        };
    }
}
