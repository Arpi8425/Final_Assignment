package com.bank.shadowledger.service;

import com.bank.shadowledger.model.LedgerEntry;
import com.bank.shadowledger.model.TransactionEvent;
import com.bank.shadowledger.repository.LedgerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LedgerServiceTest {
    private LedgerRepository repository;
    private LedgerService service;

    @BeforeEach
    void setUp() {
        repository = mock(LedgerRepository.class);
        service = new LedgerService(repository);
    }

    @Test
    void testApplyEvent_Deduplication() {
        TransactionEvent event = new TransactionEvent();
        event.setEventId("E1");
        event.setAccountId("A1");
        event.setType("credit");
        event.setAmount(100.0);
        event.setTimestamp(System.currentTimeMillis());
        when(repository.existsByEventId("E1")).thenReturn(true);
        service.applyEvent(event);
        verify(repository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testApplyEvent_NegativeBalancePrevention() {
        TransactionEvent event = new TransactionEvent();
        event.setEventId("E2");
        event.setAccountId("A1");
        event.setType("debit");
        event.setAmount(200.0);
        event.setTimestamp(System.currentTimeMillis());
        when(repository.existsByEventId("E2")).thenReturn(false);
        LedgerService spyService = spy(service);
        doReturn(100.0).when(spyService).getCurrentBalance("A1");
        assertThrows(IllegalStateException.class, () -> spyService.applyEvent(event));
        verify(repository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testApplyEvent_ValidCredit() {
        TransactionEvent event = new TransactionEvent();
        event.setEventId("E3");
        event.setAccountId("A1");
        event.setType("credit");
        event.setAmount(50.0);
        event.setTimestamp(System.currentTimeMillis());
        when(repository.existsByEventId("E3")).thenReturn(false);
        LedgerService spyService = spy(service);
        doReturn(100.0).when(spyService).getCurrentBalance("A1");
        spyService.applyEvent(event);
        verify(repository).save(any(LedgerEntry.class));
    }
}
