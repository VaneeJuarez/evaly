package com.simulator.attempt.dto;

import jakarta.validation.constraints.NotNull;

public record AnswerRequest(@NotNull Long optionId) {
}
