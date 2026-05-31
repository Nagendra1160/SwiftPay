package com.swiftpay.transaction_gateway;

import com.swiftpay.transaction_gateway.entity.Account;
import com.swiftpay.transaction_gateway.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = {"payment-initiated", "payment-completed", "payment-failed"})
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class PaymentGatewayIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    MockMvc mockMvc;
    @Autowired
    AccountRepository accountRepository;

    @BeforeEach
    void seedAccount() {
        Account account = new Account();
        account.setAccountId(1L);
        account.setBalance(new BigDecimal("1000"));
        accountRepository.save(account); // sender 1 with limited balance
    }

    private static String payment(String txnId, long sender, long receiver, String amount) {
        return "{\"transactionId\":\"" + txnId + "\",\"senderId\":" + sender
                + ",\"receiverId\":" + receiver + ",\"amount\":" + amount + ",\"currency\":\"INR\"}";
    }

    private org.springframework.test.web.servlet.ResultActions postPayment(String body) throws Exception {
        return mockMvc.perform(post("/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void acceptsValidPayment() throws Exception {
        String response = postPayment(payment("IT-VALID", 1, 2, "100"))
                .andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();
        assertTrue(response.contains("PENDING"));
    }

    @Test
    void rejectsDuplicateWith409() throws Exception {
        postPayment(payment("IT-DUP", 1, 2, "100")).andExpect(status().isAccepted());
        postPayment(payment("IT-DUP", 1, 2, "100")).andExpect(status().isConflict());
    }

    @Test
    void rejectsInsufficientBalanceWith422() throws Exception {
        postPayment(payment("IT-INSUF", 1, 2, "5000")).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void rejectsUnknownSenderWith404() throws Exception {
        postPayment(payment("IT-NOSENDER", 999, 2, "100")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRequestWith400() throws Exception {
        postPayment(payment("IT-BAD", 1, 2, "0")).andExpect(status().isBadRequest());
    }
}
