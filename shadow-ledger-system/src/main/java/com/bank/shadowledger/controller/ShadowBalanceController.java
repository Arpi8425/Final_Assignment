package com.bank.shadowledger.controller;

import com.bank.shadowledger.repository.LedgerRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/accounts")
public class ShadowBalanceController {

    private final LedgerRepository ledgerRepository;

    public ShadowBalanceController(LedgerRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
    }

    @GetMapping("/{accountId}/shadow-balance")
    public Map<String, Object> getShadowBalance(@PathVariable String accountId) {

        List<Object[]> result = ledgerRepository.findLatestBalance(accountId);

        double balance = 0.0;
        String lastEvent = null;

        if (!result.isEmpty()) {
            balance = ((Number) result.get(0)[1]).doubleValue();
            lastEvent = (String) result.get(0)[0];
        }

        Map<String, Object> response = new HashMap<>();
        response.put("accountId", accountId);
        response.put("balance", balance);
        response.put("lastEvent", lastEvent);

        return response;
    }
}
