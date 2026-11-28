package com.nexushealth.billing.service;

import com.nexushealth.billing.model.Bill;
import com.nexushealth.billing.repository.BillRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class BillingService {

    private static final BigDecimal DEFAULT_CONSULTATION_FEE = new BigDecimal("150.00");

    private final BillRepository billRepository;

    public BillingService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    public Bill generateBill(Map<String, Object> request) {
        Bill bill = new Bill();
        bill.setPatientId(Long.valueOf(request.get("patientId").toString()));
        bill.setAppointmentId(Long.valueOf(request.get("appointmentId").toString()));
        bill.setDoctorName(request.getOrDefault("doctorName", "").toString());
        bill.setConsultationFee(DEFAULT_CONSULTATION_FEE);
        bill.setMedicationFee(BigDecimal.ZERO);
        bill.setLabFee(BigDecimal.ZERO);
        bill.setTotalAmount(calculateTotal(bill));
        return billRepository.save(bill);
    }

    public Bill createBill(Bill bill) {
        bill.setTotalAmount(calculateTotal(bill));
        return billRepository.save(bill);
    }

    public Bill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found: " + id));
    }

    public List<Bill> getBillsByPatient(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    public Bill markAsPaid(Long id) {
        Bill bill = getBillById(id);
        bill.setStatus(Bill.BillStatus.PAID);
        return billRepository.save(bill);
    }

    public Bill updateFees(Long id, BigDecimal consultationFee, BigDecimal medicationFee, BigDecimal labFee) {
        Bill bill = getBillById(id);
        bill.setConsultationFee(consultationFee);
        bill.setMedicationFee(medicationFee);
        bill.setLabFee(labFee);
        bill.setTotalAmount(calculateTotal(bill));
        return billRepository.save(bill);
    }

    private BigDecimal calculateTotal(Bill bill) {
        BigDecimal total = BigDecimal.ZERO;
        if (bill.getConsultationFee() != null) total = total.add(bill.getConsultationFee());
        if (bill.getMedicationFee() != null) total = total.add(bill.getMedicationFee());
        if (bill.getLabFee() != null) total = total.add(bill.getLabFee());
        return total;
    }
}
