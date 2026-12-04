package com.simulator.auth.security;

import com.simulator.config.SecurityProperties;
import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Construye la cookie de sesión. Atributos:
 * HttpOnly; Secure según el entorno; SameSite=Lax; Path = ruta pública de la API del entorno;
 * sin Domain (cookie limitada al host). Max-Age = duración del JWT.
 */
@Component
public class AuthCookieService {

    private final SecurityProperties.Cookie cookie;
    private final String csrfCookieName;
    private final Duration ttl;

    public AuthCookieService(SecurityProperties properties) {
        this.cookie = properties.cookie();
        this.csrfCookieName = properties.csrf().cookieName();
        this.ttl = properties.jwt().ttl();
    }

    public ResponseCookie sessionCookie(String jwt) {
        return base(cookie.name(), jwt).maxAge(ttl).build();
    }

    /** Misma cookie con valor vacío y Max-Age=0: el navegador la elimina. */
    public ResponseCookie expiredCookie() {
        return base(cookie.name(), "").maxAge(Duration.ZERO).build();
    }

    /**
     * Elimina la cookie del token CSRF (mismos Path y atributos con que se creó).
     * Se usa al iniciar y cerrar sesión: cuando cambia la identidad, el frontend pide un token nuevo.
     */
    public ResponseCookie expiredCsrfCookie() {
        return base(csrfCookieName, "").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String name, String value) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookie.secure())
                .sameSite(cookie.sameSite())
                .path(cookie.path());
    }
}
