package com.altinvest.altinvestai.controller;

import com.altinvest.altinvestai.agent.AgentService;
import com.altinvest.altinvestai.dto.ChatRequest;
import com.altinvest.altinvestai.dto.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AgentService agentService;

    public ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return agentService.chat(request.sessionId(), request.message());
    }
}
