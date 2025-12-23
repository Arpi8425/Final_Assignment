package com.bank.shadowledger.consumer;

import com.bank.shadowledger.model.TransactionEvent;
import com.bank.shadowledger.service.LedgerService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {

    private final LedgerService ledgerService;

    public TransactionConsumer(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @KafkaListener(
            topics = { "transactions.raw", "transactions.corrections" },
            groupId = "shadow-ledger-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(TransactionEvent event) {
        ledgerService.applyEvent(event);
    }

}
