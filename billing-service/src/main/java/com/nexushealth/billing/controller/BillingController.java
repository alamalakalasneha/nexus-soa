package com.nexushealth.billing.controller;

import com.nexushealth.billing.model.Bill;
import com.nexushealth.billing.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bills")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Bill> generate(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(billingService.generateBill(request));
    }

    @PostMapping
    public ResponseEntity<Bill> create(@Valid @RequestBody Bill bill) {
        return ResponseEntity.ok(billingService.createBill(bill));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(billingService.getBillById(id));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Bill>> getByPatient(@PathVariable("patientId") Long patientId) {
        return ResponseEntity.ok(billingService.getBillsByPatient(patientId));
    }

    @GetMapping
    public ResponseEntity<List<Bill>> getAll() {
        return ResponseEntity.ok(billingService.getAllBills());
    }

    @PutMapping("/{id}/pay")
    public ResponseEntity<Bill> pay(@PathVariable("id") Long id) {
        return ResponseEntity.ok(billingService.markAsPaid(id));
    }

    @PutMapping("/{id}/fees")
    public ResponseEntity<Bill> updateFees(@PathVariable("id") Long id,
                                           @RequestParam("consultationFee") BigDecimal consultationFee,
                                           @RequestParam("medicationFee") BigDecimal medicationFee,
                                           @RequestParam("labFee") BigDecimal labFee) {
        return ResponseEntity.ok(billingService.updateFees(id, consultationFee, medicationFee, labFee));
    }
}