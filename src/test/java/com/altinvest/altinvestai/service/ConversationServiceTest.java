package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.entity.ChatMessage;
import com.altinvest.altinvestai.entity.ChatSession;
import com.altinvest.altinvestai.entity.MessageRole;
import com.altinvest.altinvestai.exception.SessionNotFoundException;
import com.altinvest.altinvestai.repository.ChatMessageRepository;
import com.altinvest.altinvestai.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock
    private ChatSessionRepository sessionRepository;

    @Mock
    private ChatMessageRepository messageRepository;

    private ConversationService service;

    @BeforeEach
    void setUp() {
        service = new ConversationService(sessionRepository, messageRepository);
    }

    @Test
    void createsASessionWhenNoneIsSupplied() {
        ChatSession created = ChatSession.newSession();
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(created);

        ChatSession result = service.findOrCreate(null);

        assertThat(result).isSameAs(created);
    }

    @Test
    void rejectsAnUnknownSession() {
        UUID unknown = UUID.randomUUID();
        when(sessionRepository.findById(unknown)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findOrCreate(unknown))
                .isInstanceOf(SessionNotFoundException.class)
                .hasMessageContaining(unknown.toString());
    }

    @Test
    void returnsTheLastTenMessagesOldestFirst() {
        UUID sessionId = UUID.randomUUID();
        List<ChatMessage> newestFirst = IntStream.rangeClosed(1, 10)
                .mapToObj(i -> new ChatMessage(null, MessageRole.USER, "message-" + i))
                .toList()
                .reversed();
        when(messageRepository.findTop10BySessionIdOrderByCreatedAtDesc(sessionId))
                .thenReturn(newestFirst);

        List<ChatMessage> history = service.history(sessionId);

        assertThat(history).hasSize(10);
        assertThat(history.get(0).getContent()).isEqualTo("message-1");
        assertThat(history.get(9).getContent()).isEqualTo("message-10");
    }

    @Test
    void appendsAMessageToTheSession() {
        UUID sessionId = UUID.randomUUID();
        ChatSession session = ChatSession.newSession();
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        service.append(sessionId, MessageRole.ASSISTANT, "hello");

        ArgumentCaptor<ChatMessage> captor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(messageRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(MessageRole.ASSISTANT);
        assertThat(captor.getValue().getContent()).isEqualTo("hello");
    }
}
