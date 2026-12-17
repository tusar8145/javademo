package com.example.demo.payment.cache;

// GET /emi-payments/recent/{paymentId} er response:
// payment + Redis theke muche jete r koto second baki
public record RecentPaymentResponse(RecentPayment payment, long expiresInSeconds) {
}
