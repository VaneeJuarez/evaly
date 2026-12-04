package com.simulator.auth.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;

/**
 * Obtiene el JWT de la cookie de sesión, en lugar del encabezado Authorization.
 *
 * <p>En los endpoints públicos de autenticación no devuelve token. Así, una cookie vencida o
 * inválida no impide iniciar sesión, registrarse o cerrar sesión.
 */
public class CookieBearerTokenResolver implements BearerTokenResolver {

    static final Set<String> PUBLIC_AUTH_PATHS = Set.of(
            "/api/auth/csrf", "/api/auth/login", "/api/auth/register", "/api/auth/logout");

    private final String cookieName;

    public CookieBearerTokenResolver(String cookieName) {
        this.cookieName = cookieName;
    }

    @Override
    public String resolve(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (PUBLIC_AUTH_PATHS.contains(path)) {
            return null;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
