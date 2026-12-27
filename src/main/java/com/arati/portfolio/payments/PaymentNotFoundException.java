package com.arati.portfolio.payments;
public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(String orderId) { super("Payment not found for order: " + orderId); }
}
