package com.nexushealth.patient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexushealth.patient.model.Patient;
import com.nexushealth.patient.repository.PatientRepository;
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

import java.security.Key;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PatientServiceApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired PatientRepository patientRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static Long createdPatientId;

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

    private Patient buildPatient(String name) {
        Patient p = new Patient();
        p.setName(name);
        p.setAge(35);
        p.setGender("Male");
        p.setContactNumber("555-0100");
        p.setAddress("123 Health St");
        p.setMedicalHistory("None");
        return p;
    }

    @Test
    @Order(1)
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    @Test
    @Order(2)
    void createPatient_WithValidToken_Success() throws Exception {
        String response = mockMvc.perform(post("/api/patients")
                .header("Authorization", "Bearer " + generateToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildPatient("John Doe"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andReturn().getResponse().getContentAsString();

        createdPatientId = objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    @Order(3)
    void createPatient_WithoutToken_Unauthorized() throws Exception {
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildPatient("Jane Doe"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(4)
    void getPatientById_Success() throws Exception {
        mockMvc.perform(get("/api/patients/" + createdPatientId)
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    @Order(5)
    void getAllPatients_Success() throws Exception {
        mockMvc.perform(get("/api/patients")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(6)
    void searchPatients_ByName_Success() throws Exception {
        mockMvc.perform(get("/api/patients/search?name=John")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    @Order(7)
    void updatePatient_Success() throws Exception {
        Patient updated = buildPatient("John Updated");
        mockMvc.perform(put("/api/patients/" + createdPatientId)
                .header("Authorization", "Bearer " + generateToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"));
    }

    @Test
    @Order(8)
    void deletePatient_Success() throws Exception {
        mockMvc.perform(delete("/api/patients/" + createdPatientId)
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isNoContent());
        assertThat(patientRepository.findById(createdPatientId)).isEmpty();
    }
}
