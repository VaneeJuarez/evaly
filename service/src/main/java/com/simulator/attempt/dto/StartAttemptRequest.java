package com.simulator.attempt.dto;

import jakarta.validation.constraints.NotBlank;

public record StartAttemptRequest(@NotBlank String levelCode) {
}
