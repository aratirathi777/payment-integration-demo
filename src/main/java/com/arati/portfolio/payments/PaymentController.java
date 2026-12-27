package com.arati.portfolio.payments;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PaymentDtos.PaymentResponse create(@Valid @RequestBody PaymentDtos.CreatePaymentRequest req) {
        return PaymentDtos.PaymentResponse.from(service.create(req));
    }
    @GetMapping("/{orderId}")
    public PaymentDtos.PaymentResponse get(@PathVariable String orderId) {
        return PaymentDtos.PaymentResponse.from(service.getByOrder(orderId));
    }
    @PostMapping("/webhook")
    public PaymentDtos.PaymentResponse webhook(@Valid @RequestBody PaymentDtos.WebhookRequest req) {
        return PaymentDtos.PaymentResponse.from(service.handleWebhook(req));
    }
    @ExceptionHandler(PaymentNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(PaymentNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }
}
