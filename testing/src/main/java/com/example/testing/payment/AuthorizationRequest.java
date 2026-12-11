package com.example.testing.payment;

import java.math.BigDecimal;

public record AuthorizationRequest(BigDecimal amount, String currency, String cardToken) {
}