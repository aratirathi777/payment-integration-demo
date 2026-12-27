package com.arati.portfolio.payments;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(columnNames = "idempotencyKey"))
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String orderId;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private String method; // UPI, CARD, NETBANKING (demo labels only)
    @Column(nullable = false, unique = true) private String idempotencyKey;
    private String gatewayTxnId;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.INITIATED;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    protected Payment() {}
    public Payment(String orderId, BigDecimal amount, String method, String idempotencyKey) {
        this.orderId = orderId; this.amount = amount; this.method = method; this.idempotencyKey = idempotencyKey;
    }
    /** Webhooks can arrive twice; a final state never changes again. */
    public boolean applyGatewayResult(String txnId, boolean success) {
        if (status != PaymentStatus.INITIATED) return false;
        this.gatewayTxnId = txnId;
        this.status = success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        return true;
    }
    public Long getId() { return id; }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getGatewayTxnId() { return gatewayTxnId; }
    public PaymentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
