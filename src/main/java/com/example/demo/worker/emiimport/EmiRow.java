package com.example.demo.worker.emiimport;

// Excel er ekta row, jemon lekha chilo temni (text). rowNum: Excel er row number, error message e lage.
public record EmiRow(int rowNum, String userId, String amount, String paymentDate) {
}
