package com.example.payment.repository;

import com.example.payment.dto.TransactionFilter;
import com.example.payment.entity.PaymentTransaction;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds the WHERE part of the search query. Only the filled fields of the filter are used.
 */
public final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    public static Specification<PaymentTransaction> withFilter(TransactionFilter filter, Long ownerId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // a standard user only sees his own transactions
            if (ownerId != null) {
                predicates.add(cb.equal(root.get("createdBy").get("id"), ownerId));
            }
            if (hasText(filter.getReference())) {
                String value = "%" + filter.getReference().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.<String>get("reference")), value));
            }
            if (hasText(filter.getKeyword())) {
                String value = "%" + filter.getKeyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("payer")), value),
                        cb.like(cb.lower(root.<String>get("beneficiary")), value)));
            }
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (hasText(filter.getPaymentMethod())) {
                predicates.add(cb.equal(root.get("paymentMethod"), filter.getPaymentMethod()));
            }
            if (filter.getFromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("transactionDate"), filter.getFromDate()));
            }
            if (filter.getToDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<LocalDate>get("transactionDate"), filter.getToDate()));
            }
            if (filter.getMinAmount() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<BigDecimal>get("amount"), filter.getMinAmount()));
            }
            if (filter.getMaxAmount() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<BigDecimal>get("amount"), filter.getMaxAmount()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
