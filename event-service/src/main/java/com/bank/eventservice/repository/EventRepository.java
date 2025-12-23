package com.bank.eventservice.repository;

import com.bank.eventservice.model.TransactionEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<TransactionEvent, String> {
}
