package com.example.testing.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {

    private static final BigDecimal TIER_1_LIMIT = new BigDecimal("100.00");
    private static final BigDecimal TIER_2_LIMIT = new BigDecimal("500.00");
    private static final BigDecimal RATE_TIER_1 = new BigDecimal("0.05");
    private static final BigDecimal RATE_TIER_2 = new BigDecimal("0.03");
    private static final BigDecimal RATE_TIER_3 = new BigDecimal("0.02");

    private final AuditService auditService;

    public CommissionService(AuditService auditService) {
        this.auditService = auditService;
    }

    public BigDecimal calculate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        BigDecimal rate;
        if (amount.compareTo(TIER_1_LIMIT) < 0) {
            rate = RATE_TIER_1;
        } else if (amount.compareTo(TIER_2_LIMIT) < 0) {
            rate = RATE_TIER_2;
        } else {
            rate = RATE_TIER_3;
        }

        BigDecimal commission = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        auditService.record(amount, commission);
        return commission;
    }
}