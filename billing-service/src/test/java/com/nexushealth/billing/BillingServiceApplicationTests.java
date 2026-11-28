package com.nexushealth.billing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexushealth.billing.model.Bill;
import com.nexushealth.billing.repository.BillRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.security.Key;
import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BillingServiceApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired BillRepository billRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static Long createdBillId;

    private String generateToken() {
        Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        return Jwts.builder()
                .setSubject("testuser")
                .claim("role", "USER")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @Test
    @Order(1)
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    @Test
    @Order(2)
    void generateBill_FromAppointment_Success() throws Exception {
        Map<String, Object> request = Map.of(
                "patientId", 1L,
                "appointmentId", 10L,
                "doctorName", "Dr. Smith"
        );

        String response = mockMvc.perform(post("/api/bills/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value(1))
                .andExpect(jsonPath("$.totalAmount").value(150.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        createdBillId = objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    @Order(3)
    void getBillById_Success() throws Exception {
        mockMvc.perform(get("/api/bills/" + createdBillId)
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdBillId));
    }

    @Test
    @Order(4)
    void getBillsByPatient_Success() throws Exception {
        mockMvc.perform(get("/api/bills/patient/1")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].patientId").value(1));
    }

    @Test
    @Order(5)
    void updateFees_RecalculatesTotal() throws Exception {
        mockMvc.perform(put("/api/bills/" + createdBillId + "/fees")
                .header("Authorization", "Bearer " + generateToken())
                .param("consultationFee", "200.00")
                .param("medicationFee", "50.00")
                .param("labFee", "75.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(325.00));
    }

    @Test
    @Order(6)
    void markBillAsPaid_Success() throws Exception {
        mockMvc.perform(put("/api/bills/" + createdBillId + "/pay")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        Bill bill = billRepository.findById(createdBillId).orElseThrow();
        assertThat(bill.getStatus()).isEqualTo(Bill.BillStatus.PAID);
    }

    @Test
    @Order(7)
    void getAllBills_Success() throws Exception {
        mockMvc.perform(get("/api/bills")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(8)
    void getBillWithoutToken_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/bills/" + createdBillId))
                .andExpect(status().isUnauthorized());
    }
}
