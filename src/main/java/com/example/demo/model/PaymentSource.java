package com.example.demo.model;

// Payment ta kothay theke eseche
public enum PaymentSource {
    API,           // POST /emi-payments
    EXCEL_IMPORT   // POST /emi-payments/import (background worker)
}
