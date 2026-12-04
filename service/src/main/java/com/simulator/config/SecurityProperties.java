package com.simulator.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de seguridad centralizada (prefijo {@code evaly.security}).
 * Los valores por entorno están en application-{dev,test,prod}.yml y en variables de entorno.
 */
@ConfigurationProperties(prefix = "evaly.security")
public record SecurityProperties(Jwt jwt, Cookie cookie, Csrf csrf, List<String> allowedOrigins) {

    public record Jwt(String secret, Duration ttl, String issuer) {
    }

    /** Cookie que transporta el JWT. Sin Domain: queda limitada al host que la emitió. */
    public record Cookie(String name, String path, boolean secure, String sameSite) {
    }

    public record Csrf(String cookieName, String headerName) {
    }
}
