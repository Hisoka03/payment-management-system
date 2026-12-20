package com.example.payment.service;

import com.example.payment.dto.TransactionForm;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.Role;
import com.example.payment.entity.StatusHistory;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.entity.User;
import com.example.payment.repository.PaymentTransactionRepository;
import com.example.payment.repository.StatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private PaymentTransactionRepository transactionRepository;

    @Mock
    private StatusHistoryRepository historyRepository;

    @Mock
    private SettingsService settingsService;

    @InjectMocks
    private TransactionService transactionService;

    private User manager;
    private User amira;
    private User youssef;

    @BeforeEach
    void setUp() {
        manager = user(1L, "manager", Role.PAYMENT_MANAGER);
        amira = user(2L, "amira", Role.USER);
        youssef = user(3L, "youssef", Role.USER);
    }

    @Test
    void newTransactionIsSavedAsPending() {
        when(settingsService.isActivePaymentMethod("Cash")).thenReturn(true);
        when(settingsService.getCurrency()).thenReturn("TND");
        when(transactionRepository.count()).thenReturn(10L);
        when(transactionRepository.existsByReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(PaymentTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentTransaction saved = transactionService.create(form("150.5", "Cash"), amira);

        assertEquals(TransactionStatus.PENDING, saved.getStatus());
        assertEquals("TND", saved.getCurrency());
        assertEquals(new BigDecimal("150.50"), saved.getAmount());
        assertTrue(saved.getReference().endsWith("-00011"));
        assertSame(amira, saved.getCreatedBy());
        verify(historyRepository).save(any(StatusHistory.class));
    }

    @Test
    void disabledPaymentMethodIsRefused() {
        when(settingsService.isActivePaymentMethod("Bill of Exchange")).thenReturn(false);

        assertThrows(BusinessException.class,
                () -> transactionService.create(form("80", "Bill of Exchange"), amira));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void pendingTransactionCanBeMarkedSuccessful() {
        PaymentTransaction t = transaction(5L, TransactionStatus.PENDING, amira);
        when(transactionRepository.findById(5L)).thenReturn(Optional.of(t));

        transactionService.changeStatus(5L, TransactionStatus.SUCCESSFUL, "Payment confirmed", manager);

        assertEquals(TransactionStatus.SUCCESSFUL, t.getStatus());
        ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals(TransactionStatus.PENDING, captor.getValue().getOldStatus());
        assertEquals(TransactionStatus.SUCCESSFUL, captor.getValue().getNewStatus());
        assertSame(manager, captor.getValue().getChangedBy());
    }

    @Test
    void finalStatusCannotBeChanged() {
        PaymentTransaction t = transaction(6L, TransactionStatus.FAILED, amira);
        when(transactionRepository.findById(6L)).thenReturn(Optional.of(t));

        assertThrows(BusinessException.class,
                () -> transactionService.changeStatus(6L, TransactionStatus.SUCCESSFUL, null, manager));
        assertEquals(TransactionStatus.FAILED, t.getStatus());
        verify(historyRepository, never()).save(any());
    }

    @Test
    void statusCannotGoBackToPending() {
        PaymentTransaction t = transaction(9L, TransactionStatus.PENDING, amira);
        when(transactionRepository.findById(9L)).thenReturn(Optional.of(t));

        assertThrows(BusinessException.class,
                () -> transactionService.changeStatus(9L, TransactionStatus.PENDING, null, manager));
    }

    @Test
    void onlyPendingTransactionCanBeEdited() {
        PaymentTransaction t = transaction(7L, TransactionStatus.SUCCESSFUL, amira);
        when(transactionRepository.findById(7L)).thenReturn(Optional.of(t));

        assertThrows(BusinessException.class,
                () -> transactionService.update(7L, form("99", "Cash"), manager));
    }

    @Test
    void standardUserCannotOpenTransactionOfAnotherUser() {
        PaymentTransaction t = transaction(8L, TransactionStatus.PENDING, youssef);
        when(transactionRepository.findById(8L)).thenReturn(Optional.of(t));

        assertThrows(AccessDeniedException.class, () -> transactionService.getForUser(8L, amira));
    }

    @Test
    void managerCanOpenAnyTransaction() {
        PaymentTransaction t = transaction(8L, TransactionStatus.PENDING, youssef);
        when(transactionRepository.findById(8L)).thenReturn(Optional.of(t));

        assertSame(t, transactionService.getForUser(8L, manager));
    }

    private User user(Long id, String username, Role role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setFullName(username);
        user.setRole(role);
        return user;
    }

    private PaymentTransaction transaction(Long id, TransactionStatus status, User owner) {
        PaymentTransaction t = new PaymentTransaction();
        t.setId(id);
        t.setReference("TRX-2026-" + id);
        t.setAmount(new BigDecimal("100.00"));
        t.setPaymentMethod("Cash");
        t.setStatus(status);
        t.setCreatedBy(owner);
        return t;
    }

    private TransactionForm form(String amount, String method) {
        TransactionForm form = new TransactionForm();
        form.setAmount(new BigDecimal(amount));
        form.setPaymentMethod(method);
        form.setPayer("Green Market");
        form.setBeneficiary("Print Center");
        form.setTransactionDate(LocalDate.now());
        return form;
    }
}
