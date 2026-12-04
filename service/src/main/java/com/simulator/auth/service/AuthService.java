package com.simulator.auth.service;

import com.simulator.auth.dto.LoginRequest;
import com.simulator.auth.dto.RegisterRequest;
import com.simulator.common.exception.ApiException;
import com.simulator.role.entity.Role;
import com.simulator.role.entity.RoleName;
import com.simulator.role.repository.RoleRepository;
import com.simulator.user.entity.User;
import com.simulator.user.repository.UserRepository;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    // Hash de referencia para comparar cuando el correo no existe: iguala el tiempo de respuesta
    // y evita revelar qué correos están registrados.
    private final String dummyHash;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("evaly-dummy-password");
    }

    /** El registro público siempre crea estudiantes. */
    @Transactional
    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_TAKEN", "Ya existe una cuenta con ese correo.");
        }
        return users.save(new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()),
                role(RoleName.STUDENT)));
    }

    @Transactional(readOnly = true)
    public User authenticate(LoginRequest request) {
        User user = users.findByEmail(normalizeEmail(request.email())).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user == null || !matches || !user.isEnabled()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Correo o contraseña incorrectos.");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User currentUser(Long userId) {
        return users.findById(userId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                        "Inicia sesión para continuar."));
    }

    Role role(RoleName name) {
        return roles.findByName(name)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + name + " en la base de datos"));
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
