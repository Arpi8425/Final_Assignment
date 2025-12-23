package com.bank.drift.service;

import com.bank.drift.model.CbsBalance;
import com.bank.drift.model.CorrectionEvent;
import com.bank.drift.repository.ShadowLedgerReadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DriftServiceTest {
    private ShadowLedgerReadRepository repository;
    private KafkaTemplate<String, CorrectionEvent> kafkaTemplate;
    private DriftService driftService;

    @BeforeEach
    void setUp() {
        repository = mock(ShadowLedgerReadRepository.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        driftService = new DriftService(repository, kafkaTemplate);
    }

    @Test
    void testNoDrift_NoCorrectionEventSent() {
        when(repository.fetchAllShadowBalances()).thenReturn(List.<Object[]>of(new Object[]{"A1", 100.0}));
        CbsBalance cbs = new CbsBalance();
        cbs.setAccountId("A1");
        cbs.setReportedBalance(100.0);
        driftService.processDrift(Collections.singletonList(cbs));
        verify(kafkaTemplate, never()).send(anyString(), anyString(), any(CorrectionEvent.class));
    }

    @Test
    void testPositiveDrift_CreditCorrectionEventSent() {
        when(repository.fetchAllShadowBalances()).thenReturn(List.<Object[]>of(new Object[]{"A1", 50.0}));
        CbsBalance cbs = new CbsBalance();
        cbs.setAccountId("A1");
        cbs.setReportedBalance(100.0);
        driftService.processDrift(Collections.singletonList(cbs));
        ArgumentCaptor<CorrectionEvent> captor = ArgumentCaptor.forClass(CorrectionEvent.class);
        verify(kafkaTemplate).send(eq("transactions.corrections"), eq("A1"), captor.capture());
        CorrectionEvent event = captor.getValue();
        assertEquals("A1", event.getAccountId());
        assertEquals("credit", event.getType());
        assertEquals(50.0, event.getAmount());
    }

    @Test
    void testNegativeDrift_DebitCorrectionEventSent() {
        when(repository.fetchAllShadowBalances()).thenReturn(List.<Object[]>of(new Object[]{"A1", 200.0}));
        CbsBalance cbs = new CbsBalance();
        cbs.setAccountId("A1");
        cbs.setReportedBalance(150.0);
        driftService.processDrift(Collections.singletonList(cbs));
        ArgumentCaptor<CorrectionEvent> captor = ArgumentCaptor.forClass(CorrectionEvent.class);
        verify(kafkaTemplate).send(eq("transactions.corrections"), eq("A1"), captor.capture());
        CorrectionEvent event = captor.getValue();
        assertEquals("A1", event.getAccountId());
        assertEquals("debit", event.getType());
        assertEquals(50.0, event.getAmount());
    }

    @Test
    void testMultipleAccounts_MixedDrift() {
        when(repository.fetchAllShadowBalances()).thenReturn(Arrays.<Object[]>asList(
                new Object[]{"A1", 100.0},
                new Object[]{"A2", 200.0}
        ));
        CbsBalance cbs1 = new CbsBalance();
        cbs1.setAccountId("A1");
        cbs1.setReportedBalance(120.0); // +20 drift
        CbsBalance cbs2 = new CbsBalance();
        cbs2.setAccountId("A2");
        cbs2.setReportedBalance(180.0); // -20 drift
        driftService.processDrift(Arrays.asList(cbs1, cbs2));
        ArgumentCaptor<CorrectionEvent> captor = ArgumentCaptor.forClass(CorrectionEvent.class);
        verify(kafkaTemplate, times(2)).send(eq("transactions.corrections"), anyString(), captor.capture());
        List<CorrectionEvent> events = captor.getAllValues();
        assertTrue(events.stream().anyMatch(e -> e.getAccountId().equals("A1") && e.getType().equals("credit") && e.getAmount() == 20.0));
        assertTrue(events.stream().anyMatch(e -> e.getAccountId().equals("A2") && e.getType().equals("debit") && e.getAmount() == 20.0));
    }
}
