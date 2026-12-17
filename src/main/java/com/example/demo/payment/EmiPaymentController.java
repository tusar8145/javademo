package com.example.demo.payment;

import com.example.demo.model.PaymentSource;
import com.example.demo.payment.dto.EmiPaymentRequest;
import com.example.demo.payment.dto.EmiPaymentResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emi-payments")
public class EmiPaymentController {

    private final EmiPaymentService paymentService;

    public EmiPaymentController(EmiPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // EMI pay: { "userId": 1, "amount": 1000, "paymentDate": "2026-12-17" }
    @PostMapping
    public ResponseEntity<EmiPaymentResponse> pay(@RequestBody EmiPaymentRequest request) {
        EmiPaymentResponse response = paymentService.payEmi(
                request.userId(), request.amount(), request.paymentDate(), PaymentSource.API);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Ek loan er sob payment: GET /emi-payments?loanId=1
    @GetMapping
    public List<EmiPaymentResponse> list(@RequestParam Long loanId) {
        return paymentService.findByLoan(loanId);
    }
}
