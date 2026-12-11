package com.example.testing.payment;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(String baseUrl) {
        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build();
    }

    public AuthorizationResponse authorize(AuthorizationRequest request) {
        return restClient.post()
            .uri("/payments/authorize")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .onStatus(status -> status.value() == 402, (req, res) -> {
                throw new PaymentDeclinedException("Payment declined: insufficient funds");
            })
            .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                throw new IllegalStateException("Payment provider unavailable");
            })
            .body(AuthorizationResponse.class);
    }
}