package com.simulator.auth.security;

import com.simulator.common.web.JsonErrorWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Valida el origen de las solicitudes que modifican información (POST, PUT, PATCH, DELETE).
 *
 * <ul>
 *   <li>Usa el encabezado {@code Origin}; si no viene, el origen de {@code Referer}.</li>
 *   <li>Si hay origen y no está en la lista permitida, responde 403 {@code ORIGIN_NOT_ALLOWED}.</li>
 *   <li>Si no hay ninguno de los dos (clientes que no son navegador, como curl), deja pasar:
 *       la protección CSRF sigue siendo obligatoria. Los navegadores actuales siempre envían
 *       {@code Origin} en solicitudes POST entre sitios.</li>
 * </ul>
 *
 * Es una segunda capa sobre el token CSRF, no un sustituto.
 */
public class OriginValidationFilter extends OncePerRequestFilter {

    private static final Set<String> UNSAFE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final Set<String> allowedOrigins;

    public OriginValidationFilter(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins.stream().map(OriginValidationFilter::normalize).collect(
                java.util.stream.Collectors.toUnmodifiableSet());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (UNSAFE_METHODS.contains(request.getMethod())) {
            String origin = requestOrigin(request);
            if (origin != null && !allowedOrigins.contains(normalize(origin))) {
                JsonErrorWriter.write(response, HttpStatus.FORBIDDEN, "ORIGIN_NOT_ALLOWED",
                        "El origen de la solicitud no está permitido.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private static String requestOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null) {
            return origin;
        }
        String referer = request.getHeader("Referer");
        if (referer == null) {
            return null;
        }
        try {
            URI uri = URI.create(referer);
            if (uri.getScheme() == null || uri.getHost() == null) {
                return "invalid";
            }
            return uri.getScheme() + "://" + uri.getHost() + (uri.getPort() == -1 ? "" : ":" + uri.getPort());
        } catch (IllegalArgumentException e) {
            return "invalid";
        }
    }

    private static String normalize(String origin) {
        String value = origin.trim().toLowerCase(java.util.Locale.ROOT);
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
