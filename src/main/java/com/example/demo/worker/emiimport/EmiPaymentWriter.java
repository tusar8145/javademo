package com.example.demo.worker.emiimport;

import com.example.demo.model.PaymentSource;
import com.example.demo.payment.EmiPaymentService;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

// User import e writer sorasori INSERT korto. Ekhane protiti row e rule check lage
// (loan, duplicate, amount), tai API je method use kore sei EmiPaymentService.payEmi() call kori.
//
// Kono row reject hole (EmiPaymentRejectedException):
//   1. Spring Batch puro chunk rollback kore
//   2. Tarpor chunk er row gulo ekta ekta kore, protiti alada transaction e abar lekhe ("scan")
//   3. Je row reject hoy shudhu oita skip, baki gulo save
@Component
public class EmiPaymentWriter implements ItemWriter<EmiPaymentItem> {

    private final EmiPaymentService paymentService;

    public EmiPaymentWriter(EmiPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public void write(Chunk<? extends EmiPaymentItem> chunk) {
        for (EmiPaymentItem item : chunk) {
            paymentService.payEmi(item.userId(), item.amount(), item.paymentDate(), PaymentSource.EXCEL_IMPORT);
        }
    }
}
