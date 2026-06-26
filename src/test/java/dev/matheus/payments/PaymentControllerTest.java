package dev.matheus.payments;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    MockMvc mvc;

    private static final String BODY = """
            {"amount": 100.50, "currency": "BRL", "to": "acc-123"}
            """;

    @Test
    void firstRequestCreates201() throws Exception {
        mvc.perform(post("/payments")
                        .header("Idempotency-Key", "key-A")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(header().exists("X-Correlation-Id"));
    }

    @Test
    void replaySameKeyAndBodyIsIdempotent() throws Exception {
        mvc.perform(post("/payments").header("Idempotency-Key", "key-B")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isCreated());

        mvc.perform(post("/payments").header("Idempotency-Key", "key-B")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void sameKeyDifferentBodyIsConflict() throws Exception {
        mvc.perform(post("/payments").header("Idempotency-Key", "key-C")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isCreated());

        String otherBody = """
                {"amount": 999.00, "currency": "USD", "to": "acc-999"}
                """;
        mvc.perform(post("/payments").header("Idempotency-Key", "key-C")
                        .contentType(MediaType.APPLICATION_JSON).content(otherBody))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("idempotency_conflict"))
                .andExpect(jsonPath("$.retryable").value(false));
    }

    @Test
    void invalidPayloadIs400() throws Exception {
        String invalid = """
                {"amount": -5, "currency": "", "to": "acc-1"}
                """;
        mvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.fields").isArray());
    }
}
