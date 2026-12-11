package com.example.testing.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.testing.TestcontainersConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository repository;

    @Test
    void shouldReturnOnlyTransactionsWithinDateRangeInclusive() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 10, 0, 0, 0);
        LocalDateTime end   = LocalDateTime.of(2026, 1, 20, 23, 59, 59);

        repository.saveAll(List.of(
            new Transaction(new BigDecimal("10.00"), start.minusSeconds(1)), // Fuera (antes)
            new Transaction(new BigDecimal("20.00"), start),                 // Borde inicio
            new Transaction(new BigDecimal("30.00"), start.plusDays(5)),     // Dentro
            new Transaction(new BigDecimal("40.00"), end),                   // Borde fin
            new Transaction(new BigDecimal("50.00"), end.plusSeconds(1))     // Fuera (después)
        ));

        List<Transaction> results = repository.findByCreatedAtBetweenOrderByCreatedAtAsc(start, end);

        assertThat(results)
            .extracting(Transaction::getAmount)
            .containsExactly(
                new BigDecimal("20.00"),
                new BigDecimal("30.00"),
                new BigDecimal("40.00")
            );
    }
}