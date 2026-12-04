package com.simulator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param contentDir carpeta de los audios del banco (content/audio), montada como solo lectura en Docker (A18) */
@ConfigurationProperties(prefix = "evaly.storage")
public record StorageProperties(String contentDir) {
}
