package com.arati.portfolio.payments;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class PaymentService {
    private final PaymentRepository repository;
    private final MockPaymentGateway gateway;
    public PaymentService(PaymentRepository repository, MockPaymentGateway gateway) {
        this.repository = repository; this.gateway = gateway;
    }
    /**
     * Idempotency: same idempotencyKey returns the existing payment instead of
     * charging again. This protects against double-clicks and client retries.
     */
    public Payment create(PaymentDtos.CreatePaymentRequest req) {
        return repository.findByIdempotencyKey(req.idempotencyKey()).orElseGet(() -> {
            Payment payment = repository.save(new Payment(req.orderId(), req.amount(), req.method(), req.idempotencyKey()));
            MockPaymentGateway.GatewayResult result = gateway.charge(req.amount(), req.method());
            payment.applyGatewayResult(result.txnId(), result.success());
            return repository.save(payment);
        });
    }
    /** Gateway webhook. Duplicate deliveries are safe: final state does not change. */
    public Payment handleWebhook(PaymentDtos.WebhookRequest req) {
        Payment payment = repository.findByOrderId(req.orderId())
            .orElseThrow(() -> new PaymentNotFoundException(req.orderId()));
        payment.applyGatewayResult(req.gatewayTxnId(), req.success());
        return repository.save(payment);
    }
    @Transactional(readOnly = true)
    public Payment getByOrder(String orderId) {
        return repository.findByOrderId(orderId).orElseThrow(() -> new PaymentNotFoundException(orderId));
    }
}
