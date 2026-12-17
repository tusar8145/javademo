package com.example.demo.payment.cache;

import com.example.demo.payment.log.EmiPaidEvent;
import com.example.demo.utils.redis.RedisKeys;
import com.example.demo.utils.redis.RedisService;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Payment hole Redis e 1 din er jonno rakhi.
// Redis er kaj common RedisService kore, key ar TTL ase RedisKeys e.
@Component
public class RecentPaymentCache {

    private static final Logger log = LoggerFactory.getLogger(RecentPaymentCache.class);

    private final RedisService redisService;

    public RecentPaymentCache(RedisService redisService) {
        this.redisService = redisService;
    }

    // PaymentLogListener (MongoDB) er motoi: PostgreSQL e payment COMMIT howar POR Redis e rakhi.
    // Redis bondho thakle payment thik thake, shudhu Redis e ashe na (warning dekhay).
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmiPaid(EmiPaidEvent event) {
        RecentPayment payment = new RecentPayment(
                event.paymentId(),
                event.loanId(),
                event.userId(),
                event.amount(),
                event.paymentDate(),
                event.source(),
                event.remainingAfter(),
                Instant.now());

        try {
            redisService.save(RedisKeys.emiPayment(event.paymentId()), payment, RedisKeys.EMI_PAYMENT_TTL);
        } catch (Exception e) {
            log.warn("Could not save payment {} to Redis", event.paymentId(), e);
        }
    }

    // Redis theke payment pora. 1 din par hole (ba kokhono na thakle) empty.
    public Optional<RecentPaymentResponse> find(Long paymentId) {
        String key = RedisKeys.emiPayment(paymentId);
        return redisService.get(key, RecentPayment.class)
                .map(payment -> new RecentPaymentResponse(payment, redisService.secondsLeft(key)));
    }
}
