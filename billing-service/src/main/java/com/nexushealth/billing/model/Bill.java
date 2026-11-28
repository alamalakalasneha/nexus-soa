package com.nexushealth.billing.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Long patientId;

    private Long appointmentId;

    private String doctorName;

    private BigDecimal consultationFee;
    private BigDecimal medicationFee;
    private BigDecimal labFee;
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private BillStatus status = BillStatus.PENDING;

    private LocalDateTime generatedAt = LocalDateTime.now();

    public enum BillStatus {
        PENDING, PAID, CANCELLED
    }

    public Bill() {}

    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public BigDecimal getMedicationFee() { return medicationFee; }
    public void setMedicationFee(BigDecimal medicationFee) { this.medicationFee = medicationFee; }
    public BigDecimal getLabFee() { return labFee; }
    public void setLabFee(BigDecimal labFee) { this.labFee = labFee; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BillStatus getStatus() { return status; }
    public void setStatus(BillStatus status) { this.status = status; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
}
