package com.bank.eventservice.service;

import com.bank.eventservice.model.TransactionEvent;
import com.bank.eventservice.repository.EventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProcessingService {

    private final EventRepository repository;
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public EventProcessingService(EventRepository repository,
                                  KafkaTemplate<String, TransactionEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void processEvent(TransactionEvent event) {

        if (!event.getType().equalsIgnoreCase("credit")
                && !event.getType().equalsIgnoreCase("debit")) {
            throw new IllegalArgumentException("Invalid event type");
        }

        repository.save(event);

        kafkaTemplate.send("transactions.raw",
                event.getAccountId(), event);
    }
}
