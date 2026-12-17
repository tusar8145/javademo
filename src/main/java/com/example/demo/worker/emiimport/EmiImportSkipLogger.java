package com.example.demo.worker.emiimport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.web.server.ResponseStatusException;

// Kon row keno skip holo console e dekhay, jemon:
//   EMI import: row 5 skipped: EMI for loan 3 is already paid on 2026-02-05
public class EmiImportSkipLogger implements SkipListener<EmiRow, EmiPaymentItem> {

    private static final Logger log = LoggerFactory.getLogger(EmiImportSkipLogger.class);

    @Override
    public void onSkipInProcess(EmiRow row, Throwable t) {
        log.warn("EMI import: row {} skipped: {}", row.rowNum(), t.getMessage());
    }

    @Override
    public void onSkipInWrite(EmiPaymentItem item, Throwable t) {
        String reason = t instanceof ResponseStatusException e ? e.getReason() : t.getMessage();
        log.warn("EMI import: row {} skipped: {}", item.rowNum(), reason);
    }
}
