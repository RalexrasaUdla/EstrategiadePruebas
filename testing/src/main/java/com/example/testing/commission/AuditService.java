package com.example.testing.commission;

import java.math.BigDecimal;

public interface AuditService {
    void record(BigDecimal amount, BigDecimal commission);
}