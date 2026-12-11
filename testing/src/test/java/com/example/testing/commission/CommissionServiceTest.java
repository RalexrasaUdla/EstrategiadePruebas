package com.example.testing.commission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private AuditService auditService;

    @InjectMocks
    private CommissionService service;

    @ParameterizedTest
    @CsvSource({
        "0.01,   0.00",
        "10.10,  0.51",
        "99.99,  5.00",
        "100.00, 3.00",
        "499.99, 15.00",
        "500.00, 10.00"
    })
    void shouldCalculateCommissionAcrossTiersAndRounding(String amountStr, String expectedStr) {
        BigDecimal amount = new BigDecimal(amountStr);
        BigDecimal expected = new BigDecimal(expectedStr);

        BigDecimal result = service.calculate(amount);

        assertThat(result).isEqualByComparingTo(expected);
        verify(auditService).record(amount, expected);
    }

    @ParameterizedTest
    @CsvSource({"0.00", "-0.01", "-100.00"})
    void shouldRejectNonPositiveAmounts(String invalidAmount) {
        assertThatThrownBy(() -> service.calculate(new BigDecimal(invalidAmount)))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(auditService);
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> service.calculate(null))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(auditService);
    }
}