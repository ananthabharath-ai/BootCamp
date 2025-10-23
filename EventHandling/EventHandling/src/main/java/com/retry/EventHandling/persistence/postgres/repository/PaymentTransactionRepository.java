package com.retry.EventHandling.persistence.postgres.repository;

import com.retry.EventHandling.persistence.postgres.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
}