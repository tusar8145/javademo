package com.example.demo.worker.emiimport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.batch.infrastructure.item.ItemProcessor;

// Row er format check: text theke number/date banano. Vul hole InvalidEmiRowException -> row skip.
// Business rule (loan ache kina, duplicate, amount) ekhane na, EmiPaymentService e.
public class EmiRowProcessor implements ItemProcessor<EmiRow, EmiPaymentItem> {

    @Override
    public EmiPaymentItem process(EmiRow row) {
        return new EmiPaymentItem(row.rowNum(), parseUserId(row), parseAmount(row), parseDate(row));
    }

    private static long parseUserId(EmiRow row) {
        try {
            return new BigDecimal(row.userId()).longValueExact(); // "5" ba "5.0" duitai 5
        } catch (NumberFormatException | ArithmeticException e) {
            throw new InvalidEmiRowException("Invalid user_id: '" + row.userId() + "'");
        }
    }

    private static BigDecimal parseAmount(EmiRow row) {
        try {
            return new BigDecimal(row.amount());
        } catch (NumberFormatException e) {
            throw new InvalidEmiRowException("Invalid amount: '" + row.amount() + "'");
        }
    }

    private static LocalDate parseDate(EmiRow row) {
        try {
            return LocalDate.parse(row.paymentDate()); // yyyy-MM-dd
        } catch (DateTimeParseException e) {
            throw new InvalidEmiRowException("Invalid date (use a date cell or yyyy-MM-dd): '" + row.paymentDate() + "'");
        }
    }
}
