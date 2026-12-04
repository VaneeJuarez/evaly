package com.simulator.auth.dto;

import com.simulator.user.entity.User;

/** Datos públicos del usuario autenticado. No incluye el JWT: ese solo viaja en la cookie HttpOnly. */
public record UserResponse(Long id, String fullName, String email, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().getName().name());
    }
}
