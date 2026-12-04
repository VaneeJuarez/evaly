package com.simulator.auth.service;

import com.simulator.config.AdminProperties;
import com.simulator.role.entity.RoleName;
import com.simulator.user.entity.User;
import com.simulator.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea el administrador inicial al arrancar, solo si todavía no existe ninguno.
 * Correo y contraseña vienen de EVALY_ADMIN_EMAIL y EVALY_ADMIN_PASSWORD; no hay valores por defecto.
 * La contraseña se cifra en tiempo de ejecución, así que ningún hash queda en el repositorio.
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AdminProperties admin;
    private final UserRepository users;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(AdminProperties admin, UserRepository users, AuthService authService,
            PasswordEncoder passwordEncoder) {
        this.admin = admin;
        this.users = users;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRole_Name(RoleName.ADMIN)) {
            return;
        }
        if (isBlank(admin.email()) || isBlank(admin.password())) {
            log.warn("No existe un administrador y faltan EVALY_ADMIN_EMAIL o EVALY_ADMIN_PASSWORD: no se crea ninguno.");
            return;
        }
        if (admin.password().length() < MIN_PASSWORD_LENGTH) {
            log.error("EVALY_ADMIN_PASSWORD debe tener al menos {} caracteres: no se crea el administrador.",
                    MIN_PASSWORD_LENGTH);
            return;
        }
        String email = AuthService.normalizeEmail(admin.email());
        if (users.existsByEmail(email)) {
            log.error("El correo del administrador ya pertenece a otra cuenta: no se crea el administrador.");
            return;
        }
        users.save(new User("Administrador", email, passwordEncoder.encode(admin.password()),
                authService.role(RoleName.ADMIN)));
        log.info("Administrador inicial creado.");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
