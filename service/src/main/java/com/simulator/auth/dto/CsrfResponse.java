package com.simulator.auth.dto;

/** Token CSRF para el encabezado indicado. No es una credencial de sesión. */
public record CsrfResponse(String headerName, String token) {
}
