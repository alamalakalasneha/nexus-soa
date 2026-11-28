package com.nexushealth.appointment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexushealth.appointment.client.BillingClient;
import com.nexushealth.appointment.client.PatientClient;
import com.nexushealth.appointment.model.Appointment;
import com.nexushealth.appointment.repository.AppointmentRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AppointmentServiceApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired AppointmentRepository appointmentRepository;

    @MockBean PatientClient patientClient;
    @MockBean BillingClient billingClient;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private static Long createdAppointmentId;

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

    private Appointment buildAppointment(LocalDateTime time) {
        Appointment a = new Appointment();
        a.setPatientId(1L);
        a.setDoctorName("Dr. Smith");
        a.setAppointmentTime(time);
        a.setNotes("Routine checkup");
        return a;
    }

    @Test
    @Order(1)
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    @Test
    @Order(2)
    void scheduleAppointment_Success() throws Exception {
        when(patientClient.getPatient(anyLong())).thenReturn(Map.of("id", 1L, "name", "John"));

        LocalDateTime time = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        String response = mockMvc.perform(post("/api/appointments")
                .header("Authorization", "Bearer " + generateToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildAppointment(time))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorName").value("Dr. Smith"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn().getResponse().getContentAsString();

        createdAppointmentId = objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    @Order(3)
    void scheduleAppointment_Overlap_Fails() throws Exception {
        when(patientClient.getPatient(anyLong())).thenReturn(Map.of("id", 1L));

        // Same doctor, same time slot
        Appointment existing = appointmentRepository.findById(createdAppointmentId).orElseThrow();
        mockMvc.perform(post("/api/appointments")
                .header("Authorization", "Bearer " + generateToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildAppointment(existing.getAppointmentTime()))))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @Order(4)
    void getAppointmentById_Success() throws Exception {
        mockMvc.perform(get("/api/appointments/" + createdAppointmentId)
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdAppointmentId));
    }

    @Test
    @Order(5)
    void getAppointmentsByPatient_Success() throws Exception {
        mockMvc.perform(get("/api/appointments/patient/1")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(6)
    void completeAppointment_TriggersBilling() throws Exception {
        when(billingClient.generateBill(any())).thenReturn(Map.of("id", 1L, "totalAmount", 150.0));

        mockMvc.perform(put("/api/appointments/" + createdAppointmentId + "/complete")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @Order(7)
    void cancelAppointment_Success() throws Exception {
        when(patientClient.getPatient(anyLong())).thenReturn(Map.of("id", 1L));
        LocalDateTime time = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0);
        String response = mockMvc.perform(post("/api/appointments")
                .header("Authorization", "Bearer " + generateToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(buildAppointment(time))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long newId = objectMapper.readTree(response).get("id").asLong();
        mockMvc.perform(put("/api/appointments/" + newId + "/cancel")
                .header("Authorization", "Bearer " + generateToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
