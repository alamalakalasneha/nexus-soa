package com.nexushealth.appointment.repository;

import com.nexushealth.appointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorName(String doctorName);

    @Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.doctorName = :doctorName " +
           "AND a.status = 'SCHEDULED' " +
           "AND a.appointmentTime BETWEEN :start AND :end")
    boolean existsOverlap(@Param("doctorName") String doctorName,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);
}
