package com.example.demo.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Payment baad hole ei exception.
// API te: status code (400/404/409) ar karon soho error response jay.
// Excel import e: worker oi row ta skip kore, baki row cholte thake.
public class EmiPaymentRejectedException extends ResponseStatusException {

    public EmiPaymentRejectedException(HttpStatus status, String reason) {
        super(status, reason);
    }
}
