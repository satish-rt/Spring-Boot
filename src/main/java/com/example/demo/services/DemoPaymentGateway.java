package com.example.demo.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class DemoPaymentGateway {

    public PaymentResult authorize(String outcome) {
        if ("success".equals(outcome)) {
            return new PaymentResult(true, "DEMO-" + UUID.randomUUID());
        }
        if ("failure".equals(outcome)) {
            return new PaymentResult(false, null);
        }
        throw new IllegalArgumentException("Select a supported demo payment outcome.");
    }

    public record PaymentResult(boolean approved, String transactionId) {
    }
}
