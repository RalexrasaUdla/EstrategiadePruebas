package com.example.testing.payment;

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@WireMockTest
class PaymentClientWireMockTest {

    @Test
    void shouldThrowPaymentDeclinedOn402(WireMockRuntimeInfo wmInfo) {
        stubFor(post(urlEqualTo("/payments/authorize"))
            .withHeader("Content-Type", equalTo("application/json"))
            .willReturn(aResponse()
                .withStatus(402)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {"status":"DECLINED","reason":"INSUFFICIENT_FUNDS"}
                    """)));

        PaymentClient client = new PaymentClient(wmInfo.getHttpBaseUrl());

        assertThatThrownBy(() -> client.authorize(
            new AuthorizationRequest(new BigDecimal("9999.00"), "USD", "tok_empty")
        )).isInstanceOf(PaymentDeclinedException.class);
    }

    @Test
    void shouldThrowIllegalStateOn503(WireMockRuntimeInfo wmInfo) {
        stubFor(post(urlEqualTo("/payments/authorize"))
            .willReturn(aResponse().withStatus(503)));

        PaymentClient client = new PaymentClient(wmInfo.getHttpBaseUrl());

        assertThatThrownBy(() -> client.authorize(
            new AuthorizationRequest(new BigDecimal("50.00"), "USD", "tok_visa_4242")
        )).isInstanceOf(IllegalStateException.class);
    }
}