package com.bank.drift.service;

import com.bank.drift.model.CbsBalance;
import com.bank.drift.model.CorrectionEvent;
import com.bank.drift.repository.ShadowLedgerReadRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DriftService {

    private final ShadowLedgerReadRepository repository;
    private final KafkaTemplate<String, CorrectionEvent> kafkaTemplate;

    public DriftService(ShadowLedgerReadRepository repository,
                        KafkaTemplate<String, CorrectionEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void processDrift(List<CbsBalance> cbsBalances) {

        Map<String, Double> shadowBalances = new HashMap<>();

        for (Object[] row : repository.fetchAllShadowBalances()) {
            shadowBalances.put((String) row[0], ((Number) row[1]).doubleValue());
        }

        for (CbsBalance cbs : cbsBalances) {

            double shadow = shadowBalances.getOrDefault(cbs.getAccountId(), 0.0);
            double diff = cbs.getReportedBalance() - shadow;

            if (diff == 0) {
                continue;
            }

            CorrectionEvent correction = new CorrectionEvent();
            correction.setEventId("CORR-" + cbs.getAccountId() + "-" + System.currentTimeMillis());
            correction.setAccountId(cbs.getAccountId());
            correction.setType(diff > 0 ? "credit" : "debit");
            correction.setAmount(Math.abs(diff));
            correction.setTimestamp(System.currentTimeMillis());

            kafkaTemplate.send("transactions.corrections",
                    correction.getAccountId(), correction);
        }
    }
}
