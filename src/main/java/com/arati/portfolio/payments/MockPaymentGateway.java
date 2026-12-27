package com.arati.portfolio.payments;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;
/**
 * Demo gateway. No real Paytm/PhonePe call, no credentials.
 * Deterministic rule for testing: amount 999.00 fails, everything else succeeds.
 */
@Component
public class MockPaymentGateway {
    public record GatewayResult(String txnId, boolean success) {}
    public GatewayResult charge(BigDecimal amount, String method) {
        boolean success = amount.compareTo(new BigDecimal("999.00")) != 0;
        return new GatewayResult("mock_txn_" + UUID.randomUUID(), success);
    }
}
