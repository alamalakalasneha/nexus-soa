package com.nexushealth.appointment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "billing-service")
public interface BillingClient {

    @PostMapping("/api/bills/generate")
    Object generateBill(@RequestBody Map<String, Object> billRequest);
}
