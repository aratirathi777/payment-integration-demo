package com.arati.portfolio.payments;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class PaymentApiTest {
    @Autowired MockMvc mvc;
    @Test void successfulPayment() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"ORD-1\",\"amount\":499.00,\"method\":\"UPI\",\"idempotencyKey\":\"key-1\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("SUCCESS"));
    }
    @Test void idempotencyKeyPreventsDoubleCharge() throws Exception {
        String body = "{\"orderId\":\"ORD-2\",\"amount\":199.00,\"method\":\"CARD\",\"idempotencyKey\":\"key-2\"}";
        String first = mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON).content(body))
            .andReturn().getResponse().getContentAsString();
        String second = mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON).content(body))
            .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertEquals(
            first.replaceAll(".*\"gatewayTxnId\":\"([^\"]+)\".*", "$1"),
            second.replaceAll(".*\"gatewayTxnId\":\"([^\"]+)\".*", "$1"));
    }
    @Test void failedAmountAndDuplicateWebhook() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"ORD-3\",\"amount\":999.00,\"method\":\"UPI\",\"idempotencyKey\":\"key-3\"}"))
            .andExpect(jsonPath("$.status").value("FAILED"));
        // Late/duplicate webhook must not flip a final state.
        mvc.perform(post("/api/payments/webhook").contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"ORD-3\",\"gatewayTxnId\":\"mock_late\",\"success\":true}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FAILED"));
    }
}
