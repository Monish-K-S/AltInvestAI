package com.altinvest.altinvestai.dto;

import java.util.List;

public record ChatResponse(
        String response,
        List<String> toolsUsed
) {

    public ChatResponse {
        toolsUsed = List.copyOf(toolsUsed);
    }
}
