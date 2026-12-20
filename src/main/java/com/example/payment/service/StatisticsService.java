package com.example.payment.service;

import com.example.payment.dto.DashboardStats;
import com.example.payment.dto.StatsFilter;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.repository.PaymentTransactionRepository;
import com.example.payment.repository.TransactionSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
public class StatisticsService {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_MONTH_FORMAT = DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);

    private final PaymentTransactionRepository transactionRepository;

    public StatisticsService(PaymentTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<PaymentTransaction> findTransactions(StatsFilter filter) {
        Sort sort = Sort.by(Sort.Order.asc("transactionDate"), Sort.Order.asc("id"));
        return transactionRepository.findAll(
                TransactionSpecifications.withFilter(filter.toTransactionFilter(), null), sort);
    }

    public DashboardStats compute(StatsFilter filter) {
        return computeStats(findTransactions(filter));
    }

    /**
     * Calculates the totals from a list of transactions.
     */
    public DashboardStats computeStats(List<PaymentTransaction> transactions) {
        Map<TransactionStatus, Long> counts = new EnumMap<>(TransactionStatus.class);
        Map<TransactionStatus, BigDecimal> amounts = new EnumMap<>(TransactionStatus.class);
        for (TransactionStatus status : TransactionStatus.values()) {
            counts.put(status, 0L);
            amounts.put(status, BigDecimal.ZERO);
        }

        BigDecimal total = BigDecimal.ZERO;
        Map<YearMonth, DashboardStats.MonthLine> months = new TreeMap<>();

        for (PaymentTransaction t : transactions) {
            total = total.add(t.getAmount());
            counts.merge(t.getStatus(), 1L, Long::sum);
            amounts.merge(t.getStatus(), t.getAmount(), BigDecimal::add);

            YearMonth month = YearMonth.from(t.getTransactionDate());
            DashboardStats.MonthLine line = months.computeIfAbsent(month,
                    m -> new DashboardStats.MonthLine(m.format(MONTH_FORMAT), m.format(SHORT_MONTH_FORMAT)));
            line.add(t.getAmount(), t.getStatus() == TransactionStatus.SUCCESSFUL);
        }

        DashboardStats stats = new DashboardStats();
        stats.setTotalCount(transactions.size());
        stats.setTotalAmount(total);
        stats.setSuccessfulAmount(amounts.get(TransactionStatus.SUCCESSFUL));
        stats.setSuccessfulCount(counts.get(TransactionStatus.SUCCESSFUL));
        stats.setFailedCount(counts.get(TransactionStatus.FAILED));
        stats.setPendingCount(counts.get(TransactionStatus.PENDING));
        stats.setCancelledCount(counts.get(TransactionStatus.CANCELLED));

        List<DashboardStats.StatusLine> lines = new ArrayList<>();
        for (TransactionStatus status : TransactionStatus.values()) {
            long count = counts.get(status);
            double percent = transactions.isEmpty() ? 0 : count * 100.0 / transactions.size();
            lines.add(new DashboardStats.StatusLine(status, count, amounts.get(status), percent));
        }
        stats.setStatusLines(lines);
        stats.setDonutGradient(buildDonutGradient(lines, transactions.isEmpty()));

        // bar chart: the month with the biggest amount gets the full height
        BigDecimal max = BigDecimal.ZERO;
        for (DashboardStats.MonthLine line : months.values()) {
            max = line.getAmount().max(max);
        }
        for (DashboardStats.MonthLine line : months.values()) {
            double height = max.signum() == 0 ? 0 : line.getAmount().doubleValue() * 100.0 / max.doubleValue();
            line.setHeightPercent(Math.max(height, 2));
        }
        stats.setMonthLines(new ArrayList<>(months.values()));
        return stats;
    }

    // CSS conic-gradient used to draw the donut chart without a JavaScript library
    private String buildDonutGradient(List<DashboardStats.StatusLine> lines, boolean empty) {
        if (empty) {
            return "#e5e7eb";
        }
        StringBuilder sb = new StringBuilder("conic-gradient(");
        double start = 0;
        boolean first = true;
        for (DashboardStats.StatusLine line : lines) {
            if (line.getCount() == 0) {
                continue;
            }
            double end = start + line.getPercent();
            if (!first) {
                sb.append(", ");
            }
            sb.append(String.format(Locale.ROOT, "%s %.2f%% %.2f%%", line.getStatus().getHexColor(), start, end));
            start = end;
            first = false;
        }
        return sb.append(")").toString();
    }
}
