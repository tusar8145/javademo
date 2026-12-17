package com.example.demo.utils.redis;

import java.time.Duration;

// Project er SOB Redis key ek jaygay.
// Notun kichu Redis e rakhte hole: eikhane key method + TTL jog koro, tarpor RedisService diye save koro.
//
//  Key                          Koto din thake     Ke rakhe
//  demo:emi-payment:{id}        1 din              RecentPaymentCache (payment hole)
public final class RedisKeys {

    // Sob key "demo:" diye shuru, tai Redis e onno project er key er sathe mishe jay na
    private static final String APP = "demo:";

    // ---------- EMI payment ----------
    public static final Duration EMI_PAYMENT_TTL = Duration.ofDays(1);

    public static String emiPayment(Long paymentId) {
        return APP + "emi-payment:" + paymentId;          // demo:emi-payment:5
    }

    private RedisKeys() {
        // shudhu static method, object banano lage na
    }
}
