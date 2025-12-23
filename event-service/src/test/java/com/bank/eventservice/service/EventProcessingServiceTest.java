package com.bank.eventservice.service;

import com.bank.eventservice.model.TransactionEvent;
import com.bank.eventservice.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventProcessingServiceTest {
    private EventRepository repository;
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;
    private EventProcessingService service;

    @BeforeEach
    void setUp() {
        repository = mock(EventRepository.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        service = new EventProcessingService(repository, kafkaTemplate);
    }

    @Test
    void testProcessEvent_ValidCredit() {
        TransactionEvent event = new TransactionEvent();
        event.setEventId("E1");
        event.setAccountId("A1");
        event.setType("credit");
        event.setAmount(100.0);
        event.setTimestamp(System.currentTimeMillis());
        service.processEvent(event);
        verify(repository).save(event);
        verify(kafkaTemplate).send(eq("transactions.raw"), eq("A1"), eq(event));
    }

    @Test
    void testProcessEvent_InvalidType() {
        TransactionEvent event = new TransactionEvent();
        event.setEventId("E2");
        event.setAccountId("A1");
        event.setType("invalid");
        event.setAmount(100.0);
        event.setTimestamp(System.currentTimeMillis());
        assertThrows(IllegalArgumentException.class, () -> service.processEvent(event));
        verify(repository, never()).save(any());
        verify(kafkaTemplate, never()).send(anyString(), anyString(), any());
    }
}

