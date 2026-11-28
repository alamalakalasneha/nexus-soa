package com.nexushealth.appointment.service;

import com.nexushealth.appointment.client.BillingClient;
import com.nexushealth.appointment.client.PatientClient;
import com.nexushealth.appointment.model.Appointment;
import com.nexushealth.appointment.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientClient patientClient;
    private final BillingClient billingClient;

    public AppointmentService(AppointmentRepository appointmentRepository,
                               PatientClient patientClient,
                               BillingClient billingClient) {
        this.appointmentRepository = appointmentRepository;
        this.patientClient = patientClient;
        this.billingClient = billingClient;
    }

    public Appointment schedule(Appointment appointment) {
        // Validate patient exists via inter-service call
        patientClient.getPatient(appointment.getPatientId());

        // Check for booking overlap (30-minute slots)
        LocalDateTime start = appointment.getAppointmentTime().minusMinutes(29);
        LocalDateTime end = appointment.getAppointmentTime().plusMinutes(29);
        if (appointmentRepository.existsOverlap(appointment.getDoctorName(), start, end)) {
            throw new IllegalStateException("Doctor " + appointment.getDoctorName() +
                    " already has an appointment at this time");
        }
        return appointmentRepository.save(appointment);
    }

    public Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + id));
    }

    public List<Appointment> getByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getAll() {
        return appointmentRepository.findAll();
    }

    public Appointment complete(Long id) {
        Appointment appointment = getById(id);
        appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
        Appointment saved = appointmentRepository.save(appointment);

        // Trigger billing after appointment completion
        Map<String, Object> billRequest = Map.of(
                "patientId", appointment.getPatientId(),
                "appointmentId", appointment.getId(),
                "doctorName", appointment.getDoctorName()
        );
        billingClient.generateBill(billRequest);

        return saved;
    }

    public Appointment cancel(Long id) {
        Appointment appointment = getById(id);
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }
}
