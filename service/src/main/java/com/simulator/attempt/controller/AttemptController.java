package com.simulator.attempt.controller;

import com.simulator.attempt.dto.AnswerRequest;
import com.simulator.attempt.dto.AttemptSummary;
import com.simulator.attempt.dto.CurrentSectionResponse;
import com.simulator.attempt.dto.StartAttemptRequest;
import com.simulator.attempt.service.AttemptService;
import com.simulator.common.exception.ApiException;
import com.simulator.exam.entity.Section;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Intentos del estudiante autenticado. Solo puede ver y modificar los suyos. */
@RestController
@RequestMapping("/api/attempts")
public class AttemptController {

    private final AttemptService service;

    public AttemptController(AttemptService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AttemptSummary> start(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody StartAttemptRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.start(userId(jwt), request.levelCode()));
    }

    /** Intento en curso, si existe (para continuar después de recargar o cerrar el navegador). */
    @GetMapping("/current")
    public ResponseEntity<AttemptSummary> current(@AuthenticationPrincipal Jwt jwt) {
        return service.currentAttempt(userId(jwt)).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{attemptId}/current-section")
    public CurrentSectionResponse currentSection(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attemptId) {
        return service.currentSection(userId(jwt), attemptId);
    }

    @PostMapping("/{attemptId}/sections/{section}/finish")
    public AttemptSummary finishSection(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attemptId,
            @PathVariable Section section) {
        return service.finishSection(userId(jwt), attemptId, section);
    }

    @PutMapping("/{attemptId}/answers/{attemptQuestionId}")
    public ResponseEntity<Void> answer(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attemptId,
            @PathVariable Long attemptQuestionId, @Valid @RequestBody AnswerRequest request) {
        service.answer(userId(jwt), attemptId, attemptQuestionId, request.optionId());
        return ResponseEntity.noContent().build();
    }

    /**
     * Audio de Listening, una sola vez por intento. El frontend lo descarga completo y lo reproduce sin controles;
     * una segunda solicitud recibe 410 AUDIO_ALREADY_PLAYED.
     */
    @GetMapping("/{attemptId}/listening-audios/{audioId}")
    public ResponseEntity<Resource> listeningAudio(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attemptId,
            @PathVariable Long audioId) {
        AttemptService.ListeningAudioFile file;
        try {
            file = service.serveListeningAudio(userId(jwt), attemptId, audioId);
        } catch (DataIntegrityViolationException e) {
            // Dos solicitudes simultáneas: la restricción UNIQUE dejó pasar solo una.
            throw new ApiException(HttpStatus.GONE, "AUDIO_ALREADY_PLAYED", "Este audio ya se reprodujo.");
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(file.mimeType()))
                .body(file.resource());
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
