package com.example.demo.payment.cache;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/emi-payments/recent")
public class RecentPaymentController {

    private final RecentPaymentCache cache;

    public RecentPaymentController(RecentPaymentCache cache) {
        this.cache = cache;
    }

    // Redis theke payment dekha: GET /emi-payments/recent/5
    // Database e jay na, shudhu Redis e khoje. 1 din par hole 404.
    @GetMapping("/{paymentId}")
    public RecentPaymentResponse get(@PathVariable Long paymentId) {
        return cache.find(paymentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Payment " + paymentId + " is not in Redis (not paid, or older than 1 day)"));
    }
}
