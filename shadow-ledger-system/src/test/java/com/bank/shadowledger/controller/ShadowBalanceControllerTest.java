package com.bank.shadowledger.controller;

import com.bank.shadowledger.repository.LedgerRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShadowBalanceController.class)
class ShadowBalanceControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private LedgerRepository ledgerRepository;

    @Test
    void testGetShadowBalance() throws Exception {
        when(ledgerRepository.findLatestBalance("A1")).thenReturn(List.<Object[]>of(new Object[]{"E1", 150.0}));
        mockMvc.perform(get("/accounts/A1/shadow-balance")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value("A1"))
                .andExpect(jsonPath("$.balance").value(150.0))
                .andExpect(jsonPath("$.lastEvent").value("E1"));
    }
}
