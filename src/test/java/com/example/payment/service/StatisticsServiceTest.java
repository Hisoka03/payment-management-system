package com.example.payment.service;

import com.example.payment.dto.DashboardStats;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.repository.PaymentTransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class StatisticsServiceTest {

    private final StatisticsService statisticsService =
            new StatisticsService(mock(PaymentTransactionRepository.class));

    @Test
    void computesTotalsAndCountsByStatus() {
        List<PaymentTransaction> list = List.of(
                tx("100.00", TransactionStatus.SUCCESSFUL, LocalDate.of(2026, 11, 3)),
                tx("50.50", TransactionStatus.SUCCESSFUL, LocalDate.of(2026, 11, 20)),
                tx("200.00", TransactionStatus.FAILED, LocalDate.of(2026, 12, 1)),
                tx("25.00", TransactionStatus.PENDING, LocalDate.of(2026, 12, 5)));

        DashboardStats stats = statisticsService.computeStats(list);

        assertEquals(4, stats.getTotalCount());
        assertEquals(0, new BigDecimal("375.50").compareTo(stats.getTotalAmount()));
        assertEquals(0, new BigDecimal("150.50").compareTo(stats.getSuccessfulAmount()));
        assertEquals(2, stats.getSuccessfulCount());
        assertEquals(1, stats.getFailedCount());
        assertEquals(1, stats.getPendingCount());
        assertEquals(0, stats.getCancelledCount());
        assertEquals(2, stats.getMonthLines().size());
        assertEquals("November 2026", stats.getMonthLines().get(0).getMonth());
        assertEquals(50.0, stats.getStatusLines().get(1).getPercent(), 0.001); // SUCCESSFUL = 2 of 4
        assertEquals(50.0, stats.getSuccessRate(), 0.001);
        assertTrue(stats.getDonutGradient().startsWith("conic-gradient("));
        // December (225.00) is the biggest month so its bar has the full height
        assertEquals(100.0, stats.getMonthLines().get(1).getHeightPercent(), 0.001);
    }

    @Test
    void emptyListGivesZero() {
        DashboardStats stats = statisticsService.computeStats(List.of());

        assertEquals(0, stats.getTotalCount());
        assertEquals(0, BigDecimal.ZERO.compareTo(stats.getTotalAmount()));
        assertEquals(0.0, stats.getStatusLines().get(0).getPercent(), 0.001);
    }

    private PaymentTransaction tx(String amount, TransactionStatus status, LocalDate date) {
        PaymentTransaction t = new PaymentTransaction();
        t.setAmount(new BigDecimal(amount));
        t.setStatus(status);
        t.setTransactionDate(date);
        return t;
    }
}
