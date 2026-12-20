package com.example.payment.repository;

import com.example.payment.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {

    List<StatusHistory> findByTransactionIdOrderByChangedAtAsc(Long transactionId);

    // last real status changes (the creation lines have no old status)
    List<StatusHistory> findTop10ByOldStatusIsNotNullOrderByChangedAtDesc();
}
