package com.nexushealth.patient.controller;

import com.nexushealth.patient.model.Patient;
import com.nexushealth.patient.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    @Value("${server.port}")
    private String serverPort;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    public ResponseEntity<Patient> create(@RequestBody Patient patient) {
        return ResponseEntity.ok(patientService.createPatient(patient));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAll() {
        System.out.println("GET /api/patients handled by port: " + serverPort);
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Patient>> search(@RequestParam("name") String name) {
        return ResponseEntity.ok(patientService.searchPatients(name));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> update(@PathVariable("id") Long id, @RequestBody Patient patient) {
        return ResponseEntity.ok(patientService.updatePatient(id, patient));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/instance")
    public ResponseEntity<String> getInstance() {
        return ResponseEntity.ok("Handled by patient-service on port: " + serverPort);
    }
}