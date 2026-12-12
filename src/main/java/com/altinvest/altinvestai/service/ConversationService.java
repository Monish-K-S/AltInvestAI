package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.entity.ChatMessage;
import com.altinvest.altinvestai.entity.ChatSession;
import com.altinvest.altinvestai.entity.MessageRole;
import com.altinvest.altinvestai.exception.SessionNotFoundException;
import com.altinvest.altinvestai.repository.ChatMessageRepository;
import com.altinvest.altinvestai.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

    static final int HISTORY_LIMIT = 10;

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;

    public ConversationService(ChatSessionRepository sessionRepository,
                               ChatMessageRepository messageRepository) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public ChatSession findOrCreate(UUID sessionId) {
        if (sessionId == null) {
            return sessionRepository.save(ChatSession.newSession());
        }
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> history(UUID sessionId) {
        List<ChatMessage> recent = messageRepository.findTop10BySessionIdOrderByCreatedAtDesc(sessionId);
        List<ChatMessage> oldestFirst = new ArrayList<>(recent);
        Collections.reverse(oldestFirst);
        return List.copyOf(oldestFirst);
    }

    @Transactional
    public void append(UUID sessionId, MessageRole role, String content) {
        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
        messageRepository.save(new ChatMessage(session, role, content));
        session.touch();
    }
}
