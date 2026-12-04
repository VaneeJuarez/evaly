package com.simulator.auth.controller;

import com.simulator.auth.dto.CsrfResponse;
import com.simulator.auth.dto.LoginRequest;
import com.simulator.auth.dto.RegisterRequest;
import com.simulator.auth.dto.UserResponse;
import com.simulator.auth.security.AuthCookieService;
import com.simulator.auth.security.JwtService;
import com.simulator.auth.service.AuthService;
import com.simulator.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticación con JWT en cookie HttpOnly. Ninguna respuesta incluye el JWT en el cuerpo.
 * Todas las operaciones POST requieren el token CSRF (ver {@link #csrf}).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AuthCookieService cookies;

    public AuthController(AuthService authService, JwtService jwtService, AuthCookieService cookies) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.cookies = cookies;
    }

    /** Entrega el token CSRF y, si no existía, establece su cookie HttpOnly. */
    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withSession(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return withSession(HttpStatus.OK, authService.authenticate(request));
    }

    /** Elimina la cookie de sesión y la de CSRF. Funciona aunque el JWT ya haya vencido. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.expiredCookie().toString(),
                        cookies.expiredCsrfCookie().toString())
                .build();
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return UserResponse.from(authService.currentUser(Long.valueOf(jwt.getSubject())));
    }

    /**
     * Establece la cookie de sesión y descarta el token CSRF anterior: al cambiar la identidad,
     * el frontend debe pedir un token nuevo.
     */
    private ResponseEntity<UserResponse> withSession(HttpStatus status, User user) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookies.sessionCookie(jwtService.issue(user)).toString(),
                        cookies.expiredCsrfCookie().toString())
                .body(UserResponse.from(user));
    }
}
