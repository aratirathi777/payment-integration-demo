package com.arati.portfolio.payments;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
public final class PaymentDtos {
    private PaymentDtos() {}
    public record CreatePaymentRequest(
        @NotBlank String orderId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String method,
        @NotBlank String idempotencyKey) {}
    public record WebhookRequest(@NotBlank String orderId, @NotBlank String gatewayTxnId, boolean success) {}
    public record PaymentResponse(Long id, String orderId, BigDecimal amount, String method,
                                  String gatewayTxnId, PaymentStatus status, Instant createdAt) {
        static PaymentResponse from(Payment p) {
            return new PaymentResponse(p.getId(), p.getOrderId(), p.getAmount(), p.getMethod(),
                p.getGatewayTxnId(), p.getStatus(), p.getCreatedAt());
        }
    }
}
