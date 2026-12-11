package com.example.testing.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime start,
        LocalDateTime end
    );
}