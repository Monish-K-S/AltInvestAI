package com.altinvest.altinvestai.dto;

import java.util.List;
import java.util.UUID;

public record ChatResponse(
        UUID sessionId,
        String response,
        List<String> toolsUsed
) {

    public ChatResponse {
        toolsUsed = List.copyOf(toolsUsed);
    }
}
