package com.bank.eventservice.controller;

import com.bank.eventservice.model.TransactionEvent;
import com.bank.eventservice.service.EventProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventProcessingService service;

    public EventController(EventProcessingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createEvent(@Valid @RequestBody TransactionEvent event) {
        service.processEvent(event);
    }
}
