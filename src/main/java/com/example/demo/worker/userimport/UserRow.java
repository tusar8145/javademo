package com.example.demo.worker.userimport;

// Excel er ekta row. Reader eta banay, processor check kore, writer DB te likhe.
public record UserRow(String name, String email) {
}
