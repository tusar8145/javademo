package com.example.demo.payment.log;

import com.example.demo.model.PaymentLog;
import org.springframework.data.mongodb.repository.MongoRepository;

// JpaRepository na, MongoRepository: tai Spring bujhe eta MongoDB te jabe, PostgreSQL e na
public interface PaymentLogRepository extends MongoRepository<PaymentLog, String> {
}
