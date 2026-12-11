package com.example.testing.payment;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.DslPart;
import au.com.dius.pact.consumer.dsl.LambdaDsl;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payment-provider")
class PaymentAuthorizationPactTest {

    @Pact(consumer = "checkout-service")
    V4Pact authorizePaymentPact(PactDslWithProvider builder) {
        DslPart requestBody = LambdaDsl.newJsonBody(body -> {
            body.decimalType("amount", 150.00);
            body.stringType("currency", "USD");
            body.stringType("cardToken", "tok_visa_4242");
        }).build();

        DslPart responseBody = LambdaDsl.newJsonBody(body -> {
            body.uuid("authorizationId");
            body.stringValue("status", "AUTHORIZED");
        }).build();

        return builder
            .given("card token tok_visa_4242 has sufficient funds")
            .uponReceiving("a request to authorize a payment")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(requestBody)
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(responseBody)
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "authorizePaymentPact")
    void shouldAuthorizePaymentMatchingContract(MockServer mockServer) {
        PaymentClient client = new PaymentClient(mockServer.getUrl());

        AuthorizationResponse response = client.authorize(
            new AuthorizationRequest(new BigDecimal("150.00"), "USD", "tok_visa_4242")
        );

        assertThat(response.status()).isEqualTo("AUTHORIZED");
        assertThat(response.authorizationId()).isNotNull();
    }
}