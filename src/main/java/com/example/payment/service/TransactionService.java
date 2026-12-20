package com.example.payment.service;

import com.example.payment.dto.TransactionFilter;
import com.example.payment.dto.TransactionForm;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.Role;
import com.example.payment.entity.StatusHistory;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.entity.User;
import com.example.payment.repository.PaymentTransactionRepository;
import com.example.payment.repository.StatusHistoryRepository;
import com.example.payment.repository.TransactionSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {

    private static final int PAGE_SIZE = 15;
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("transactionDate"), Sort.Order.desc("id"));

    private final PaymentTransactionRepository transactionRepository;
    private final StatusHistoryRepository historyRepository;
    private final SettingsService settingsService;

    public TransactionService(PaymentTransactionRepository transactionRepository,
                              StatusHistoryRepository historyRepository,
                              SettingsService settingsService) {
        this.transactionRepository = transactionRepository;
        this.historyRepository = historyRepository;
        this.settingsService = settingsService;
    }

    /**
     * Search with pagination. A standard user only gets his own transactions.
     */
    public Page<PaymentTransaction> search(TransactionFilter filter, User currentUser) {
        Long ownerId = currentUser.getRole() == Role.USER ? currentUser.getId() : null;
        Pageable pageable = PageRequest.of(Math.max(filter.getPage(), 0), PAGE_SIZE, DEFAULT_SORT);
        return transactionRepository.findAll(TransactionSpecifications.withFilter(filter, ownerId), pageable);
    }

    /**
     * Same search without pagination (used by the REST API, the dashboard and the CSV export).
     */
    public List<PaymentTransaction> searchAll(TransactionFilter filter, Long ownerId) {
        return transactionRepository.findAll(TransactionSpecifications.withFilter(filter, ownerId), DEFAULT_SORT);
    }

    public PaymentTransaction getById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    /**
     * Returns the transaction if the user is allowed to see it.
     */
    public PaymentTransaction getForUser(Long id, User currentUser) {
        PaymentTransaction transaction = getById(id);
        if (currentUser.getRole() == Role.USER
                && !transaction.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only see your own transactions");
        }
        return transaction;
    }

    @Transactional
    public PaymentTransaction create(TransactionForm form, User currentUser) {
        if (!settingsService.isActivePaymentMethod(form.getPaymentMethod())) {
            throw new BusinessException("Please choose a valid payment method.");
        }

        PaymentTransaction transaction = new PaymentTransaction();
        copyForm(form, transaction);
        transaction.setReference(generateReference());
        transaction.setCurrency(settingsService.getCurrency());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedBy(currentUser);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(transaction.getCreatedAt());

        PaymentTransaction saved = transactionRepository.save(transaction);
        historyRepository.save(new StatusHistory(saved, null, TransactionStatus.PENDING, currentUser,
                LocalDateTime.now(), "Transaction registered"));
        return saved;
    }

    @Transactional
    public PaymentTransaction update(Long id, TransactionForm form, User currentUser) {
        PaymentTransaction transaction = getById(id);
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new BusinessException("Only pending transactions can be modified.");
        }
        boolean methodChanged = !transaction.getPaymentMethod().equals(form.getPaymentMethod());
        if (methodChanged && !settingsService.isActivePaymentMethod(form.getPaymentMethod())) {
            throw new BusinessException("Please choose a valid payment method.");
        }

        copyForm(form, transaction);
        transaction.setUpdatedAt(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }

    /**
     * Pending -> Successful / Failed / Cancelled. A final status cannot be changed again.
     */
    @Transactional
    public PaymentTransaction changeStatus(Long id, TransactionStatus newStatus, String comment, User currentUser) {
        PaymentTransaction transaction = getById(id);
        TransactionStatus oldStatus = transaction.getStatus();

        if (oldStatus.isFinalStatus()) {
            throw new BusinessException("This transaction is already " + oldStatus.getLabel().toLowerCase()
                    + ", its status cannot be changed.");
        }
        if (newStatus == null || newStatus == TransactionStatus.PENDING) {
            throw new BusinessException("Please choose Successful, Failed or Cancelled.");
        }

        transaction.setStatus(newStatus);
        transaction.setUpdatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        String text = (comment == null || comment.isBlank()) ? null : comment.trim();
        historyRepository.save(new StatusHistory(transaction, oldStatus, newStatus, currentUser,
                LocalDateTime.now(), text));
        return transaction;
    }

    public List<StatusHistory> getHistory(Long transactionId) {
        return historyRepository.findByTransactionIdOrderByChangedAtAsc(transactionId);
    }

    public List<StatusHistory> latestStatusChanges() {
        return historyRepository.findTop10ByOldStatusIsNotNullOrderByChangedAtDesc();
    }

    public List<PaymentTransaction> pendingOldestFirst() {
        return transactionRepository.findByStatusOrderByTransactionDateAsc(TransactionStatus.PENDING);
    }

    public List<PaymentTransaction> failedLatestFirst() {
        return transactionRepository.findByStatusOrderByTransactionDateDesc(TransactionStatus.FAILED);
    }

    public Map<TransactionStatus, Long> countByStatus() {
        Map<TransactionStatus, Long> counts = new EnumMap<>(TransactionStatus.class);
        for (TransactionStatus status : TransactionStatus.values()) {
            counts.put(status, transactionRepository.countByStatus(status));
        }
        return counts;
    }

    public TransactionForm toForm(PaymentTransaction transaction) {
        TransactionForm form = new TransactionForm();
        form.setAmount(transaction.getAmount());
        form.setPaymentMethod(transaction.getPaymentMethod());
        form.setPayer(transaction.getPayer());
        form.setBeneficiary(transaction.getBeneficiary());
        form.setTransactionDate(transaction.getTransactionDate());
        form.setDescription(transaction.getDescription());
        return form;
    }

    private void copyForm(TransactionForm form, PaymentTransaction transaction) {
        transaction.setAmount(form.getAmount().setScale(2, RoundingMode.HALF_UP));
        transaction.setPaymentMethod(form.getPaymentMethod().trim());
        transaction.setPayer(form.getPayer().trim());
        transaction.setBeneficiary(form.getBeneficiary().trim());
        transaction.setTransactionDate(form.getTransactionDate());
        String description = form.getDescription();
        transaction.setDescription(description == null || description.isBlank() ? null : description.trim());
    }

    // reference like TRX-2026-00097
    private String generateReference() {
        int year = LocalDate.now().getYear();
        long next = transactionRepository.count() + 1;
        String reference = String.format("TRX-%d-%05d", year, next);
        while (transactionRepository.existsByReference(reference)) {
            next++;
            reference = String.format("TRX-%d-%05d", year, next);
        }
        return reference;
    }
}
