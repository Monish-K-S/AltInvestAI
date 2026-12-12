package com.altinvest.altinvestai.agent;

import com.altinvest.altinvestai.dto.ChatResponse;
import com.altinvest.altinvestai.exception.AgentUnavailableException;
import com.altinvest.altinvestai.tools.OpportunityTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chatClient;
    private final OpportunityTools tools;
    private final ToolCallRecorder recorder;

    public AgentService(ChatClient chatClient, OpportunityTools tools, ToolCallRecorder recorder) {
        this.chatClient = chatClient;
        this.tools = tools;
        this.recorder = recorder;
    }

    public ChatResponse chat(String message) {
        recorder.clear();
        try {
            String answer = chatClient.prompt()
                    .user(message)
                    .tools(tools)
                    .call()
                    .content();
            return new ChatResponse(answer, recorder.drain());
        } catch (RuntimeException exception) {
            recorder.clear();
            log.error("Investment assistant call failed", exception);
            throw new AgentUnavailableException(
                    "The investment assistant is temporarily unavailable. Please try again.", exception);
        }
    }
}
