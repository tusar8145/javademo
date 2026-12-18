package com.example.demo.payment;

import com.example.demo.common.PageResponse;
import com.example.demo.model.PaymentSource;
import com.example.demo.payment.dto.EmiPaymentRequest;
import com.example.demo.payment.dto.EmiPaymentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    public ResponseEntity<EmiPaymentResponse> pay(@Valid @RequestBody EmiPaymentRequest request) {
        EmiPaymentResponse response = paymentService.payEmi(
                request.userId(), request.amount(), request.paymentDate(), PaymentSource.API);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Ek loan er payment, page kore: GET /emi-payments?loanId=1&page=0&size=20
    @GetMapping
    public PageResponse<EmiPaymentResponse> list(
            @RequestParam Long loanId,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or more") int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = PageResponse.MAX_SIZE, message = "size can be at most 100") int size) {
        return paymentService.findByLoan(loanId, page, size);
    }
}
