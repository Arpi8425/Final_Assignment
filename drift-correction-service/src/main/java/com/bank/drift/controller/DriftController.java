package com.bank.drift.controller;

import com.bank.drift.model.CbsBalance;
import com.bank.drift.model.ManualCorrectionRequest;
import com.bank.drift.model.TransactionEvent;
import com.bank.drift.service.DriftService;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DriftController {

    private final DriftService driftService;
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public DriftController(
            DriftService driftService,
            KafkaTemplate<String, TransactionEvent> kafkaTemplate) {
        this.driftService = driftService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/drift-check")
    @ResponseStatus(HttpStatus.OK)
    public void driftCheck(@RequestBody List<CbsBalance> balances) {
        driftService.processDrift(balances);
    }

    @PostMapping("/correct/{accountId}")
    @ResponseStatus(HttpStatus.OK)
    public void manualCorrection(
            @PathVariable String accountId,
            @RequestBody ManualCorrectionRequest request) {

        TransactionEvent event = new TransactionEvent();
        event.setEventId("MANUAL-CORR-" + accountId + "-" + System.currentTimeMillis());
        event.setAccountId(accountId);
        event.setType(request.getType().toLowerCase());
        event.setAmount(request.getAmount());
        event.setTimestamp(System.currentTimeMillis());

        kafkaTemplate.send(
                "transactions.corrections",
                accountId,
                event
        );
    }
}
