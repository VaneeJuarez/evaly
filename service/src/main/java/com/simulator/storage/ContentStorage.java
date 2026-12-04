package com.simulator.storage;

import com.simulator.common.exception.ApiException;
import com.simulator.config.StorageProperties;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Lectura de los audios del banco. Las rutas guardadas en la base son relativas a content-dir. */
@Service
public class ContentStorage {

    private static final Logger log = LoggerFactory.getLogger(ContentStorage.class);

    private final Path baseDir;

    public ContentStorage(StorageProperties properties) {
        this.baseDir = Path.of(properties.contentDir()).toAbsolutePath().normalize();
        if (!Files.isDirectory(baseDir)) {
            log.warn("La carpeta de contenido {} no existe: los audios del banco no estarán disponibles.", baseDir);
        }
    }

    public Resource load(String relativePath) {
        Path file = baseDir.resolve(relativePath).normalize();
        if (!file.startsWith(baseDir)) {
            throw new IllegalArgumentException("Ruta fuera de la carpeta de contenido: " + relativePath);
        }
        if (!Files.isRegularFile(file)) {
            log.error("Falta el archivo de contenido {}", file);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "CONTENT_MISSING",
                    "No se encontró el audio. Avisa al administrador.");
        }
        return new FileSystemResource(file);
    }
}
