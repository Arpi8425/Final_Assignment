package com.bank.drift.controller;

import com.bank.drift.model.CbsBalance;
import com.bank.drift.model.ManualCorrectionRequest;
import com.bank.drift.model.TransactionEvent;
import com.bank.drift.service.DriftService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DriftController.class)
class DriftControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DriftService driftService;

    @MockBean
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @Test
    void testDriftCheckEndpoint_CallsService() throws Exception {
        String json = "[{\"accountId\":\"A1\",\"reportedBalance\":100.0}]";
        mockMvc.perform(post("/drift-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk());
        verify(driftService).processDrift(any(List.class));
    }

    @Test
    void testManualCorrectionEndpoint_SendsEvent() throws Exception {
        String json = "{\"type\":\"credit\",\"amount\":50.0}";
        mockMvc.perform(post("/correct/A1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk());
        verify(kafkaTemplate).send(eq("transactions.corrections"), eq("A1"), any(TransactionEvent.class));
    }
}

