package com.example.testing.payment;

import java.util.UUID;

public record AuthorizationResponse(UUID authorizationId, String status) {
}