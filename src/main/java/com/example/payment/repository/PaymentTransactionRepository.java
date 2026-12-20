package com.example.payment.repository;

import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long>,
        JpaSpecificationExecutor<PaymentTransaction> {

    boolean existsByReference(String reference);

    long countByStatus(TransactionStatus status);

    List<PaymentTransaction> findByStatusOrderByTransactionDateAsc(TransactionStatus status);

    List<PaymentTransaction> findByStatusOrderByTransactionDateDesc(TransactionStatus status);
}
