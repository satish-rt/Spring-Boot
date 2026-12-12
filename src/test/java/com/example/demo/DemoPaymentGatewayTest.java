package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.example.demo.services.DemoPaymentGateway;

class DemoPaymentGatewayTest {

    private final DemoPaymentGateway gateway = new DemoPaymentGateway();

    @Test
    void approvesDemoPaymentAndReturnsDemoTransactionId() {
        DemoPaymentGateway.PaymentResult result = gateway.authorize("success");

        assertTrue(result.approved());
        assertNotNull(result.transactionId());
        assertTrue(result.transactionId().startsWith("DEMO-"));
    }

    @Test
    void canSimulateDeclinedPayment() {
        DemoPaymentGateway.PaymentResult result = gateway.authorize("failure");

        assertFalse(result.approved());
        assertNull(result.transactionId());
    }

    @Test
    void rejectsUnknownOutcomes() {
        assertThrows(IllegalArgumentException.class, () -> gateway.authorize("anything-else"));
    }
}
