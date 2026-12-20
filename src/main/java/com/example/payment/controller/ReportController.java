package com.example.payment.controller;

import com.example.payment.dto.StatsFilter;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.service.StatisticsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'PAYMENT_MANAGER')")
public class ReportController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final StatisticsService statisticsService;

    public ReportController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * CSV file with ";" as separator so it opens directly in Excel.
     */
    @GetMapping("/export")
    public void exportCsv(@ModelAttribute StatsFilter filter, HttpServletResponse response) throws IOException {
        List<PaymentTransaction> transactions = statisticsService.findTransactions(filter);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"transactions_report_" + LocalDate.now() + ".csv\"");

        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF'); // BOM, so Excel reads the file as UTF-8
        writer.println("Reference;Date;Amount;Currency;Payment method;Payer;Beneficiary;Status;Created by");
        for (PaymentTransaction t : transactions) {
            writer.println(String.join(";",
                    t.getReference(),
                    t.getTransactionDate().format(DATE_FORMAT),
                    t.getAmount().toPlainString().replace('.', ','),
                    t.getCurrency(),
                    csv(t.getPaymentMethod()),
                    csv(t.getPayer()),
                    csv(t.getBeneficiary()),
                    t.getStatus().getLabel(),
                    t.getCreatedBy().getUsername()));
        }
        writer.flush();
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(";") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
