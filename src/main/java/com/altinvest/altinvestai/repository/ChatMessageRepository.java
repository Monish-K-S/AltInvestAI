package com.altinvest.altinvestai.repository;

import com.altinvest.altinvestai.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findTop10BySessionIdOrderByCreatedAtDesc(UUID sessionId);
}
