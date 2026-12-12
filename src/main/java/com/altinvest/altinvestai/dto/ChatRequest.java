package com.altinvest.altinvestai.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record ChatRequest(
        UUID sessionId,

        @NotBlank(message = "message must not be blank")
        String message
) {
}
