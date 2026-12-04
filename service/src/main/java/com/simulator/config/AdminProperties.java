package com.simulator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Credenciales del administrador inicial. Solo llegan por variables de entorno. */
@ConfigurationProperties(prefix = "evaly.admin")
public record AdminProperties(String email, String password) {
}
