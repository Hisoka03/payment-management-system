package com.example.payment.config;

import com.example.payment.entity.AppSetting;
import com.example.payment.entity.PaymentMethod;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.Role;
import com.example.payment.entity.StatusHistory;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.entity.User;
import com.example.payment.repository.AppSettingRepository;
import com.example.payment.repository.PaymentMethodRepository;
import com.example.payment.repository.PaymentTransactionRepository;
import com.example.payment.repository.StatusHistoryRepository;
import com.example.payment.repository.UserRepository;
import com.example.payment.service.SettingsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Inserts fake data at startup (users, payment methods and about 100 transactions).
 * Nothing is inserted if the database already contains users.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private static final int NUMBER_OF_TRANSACTIONS = 96;

    private static final String[] PAYERS = {
            "Green Market", "Atlas Catering", "Blue Sky Travel", "Nova Software", "Medina Bookshop",
            "City Pharmacy", "Sunrise Hotel", "Delta Logistics", "Prime Fitness Club", "Olive Tree Restaurant",
            "Smart Phone Shop", "Horizon School"
    };

    private static final String[] BENEFICIARIES = {
            "Office Supplies Co.", "City Electric", "Water Utility", "Internet Provider", "Cleaning Services",
            "Furniture House", "Print Center", "Fuel Station", "Security Company", "IT Maintenance",
            "Main Office Rent", "Insurance Agency"
    };

    private static final String[] DESCRIPTIONS = {
            "Paper and printer ink", "Electricity bill", "Water bill", "Monthly internet subscription",
            "Office cleaning", "Two desks and chairs", "Flyers and business cards", "Fuel for delivery van",
            "Security service", "Computer repair", "Monthly rent", "Car insurance"
    };

    private static final String[] METHODS = {"Bank Card", "Bank Transfer", "Cash", "Cheque", "Mobile Payment"};

    private static final String[] SUCCESS_COMMENTS = {"Payment confirmed", "Amount received", "Checked and validated"};
    private static final String[] FAILED_COMMENTS = {"Insufficient funds", "Wrong account details", "Payment refused"};
    private static final String[] CANCELLED_COMMENTS = {"Cancelled at customer request", "Duplicate entry", "Order cancelled"};

    private final UserRepository userRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final StatusHistoryRepository historyRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final AppSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;

    // fixed seed: the same fake data is generated at each start
    private final Random random = new Random(2026);

    public DataLoader(UserRepository userRepository, PaymentTransactionRepository transactionRepository,
                      StatusHistoryRepository historyRepository, PaymentMethodRepository paymentMethodRepository,
                      AppSettingRepository settingRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.historyRepository = historyRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.settingRepository = settingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data, fake data not loaded");
            return;
        }

        settingRepository.save(new AppSetting(SettingsService.CURRENCY_KEY, "TND"));

        for (String method : METHODS) {
            paymentMethodRepository.save(new PaymentMethod(method, true));
        }
        paymentMethodRepository.save(new PaymentMethod("Bill of Exchange", false));

        createUser("admin", "Admin Account", "admin@example.com", "admin123", Role.ADMIN, true);
        User sami = createUser("manager", "Sami Haddad", "sami.haddad@example.com", "manager123",
                Role.PAYMENT_MANAGER, true);
        User leila = createUser("leila", "Leila Mansour", "leila.mansour@example.com", "manager123",
                Role.PAYMENT_MANAGER, true);
        User amira = createUser("amira", "Amira Trabelsi", "amira.trabelsi@example.com", "user123",
                Role.USER, true);
        User youssef = createUser("youssef", "Youssef Gharbi", "youssef.gharbi@example.com", "user123",
                Role.USER, true);
        User karim = createUser("karim", "Karim Jaziri", "karim.jaziri@example.com", "user123",
                Role.USER, false);

        createTransactions(List.of(sami, leila), amira, youssef, karim);

        log.info("Fake data loaded: {} users, {} transactions", userRepository.count(), transactionRepository.count());
    }

    private User createUser(String username, String fullName, String email, String password, Role role,
                            boolean active) {
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setActive(active);
        user.setCreatedAt(LocalDateTime.now().minusMonths(6));
        return userRepository.save(user);
    }

    private void createTransactions(List<User> managers, User amira, User youssef, User karim) {
        // random dates in the last 150 days, sorted so the references follow the dates
        List<Integer> daysAgoList = new ArrayList<>();
        for (int i = 0; i < NUMBER_OF_TRANSACTIONS; i++) {
            daysAgoList.add(random.nextInt(150));
        }
        daysAgoList.sort(Collections.reverseOrder());

        LocalDateTime now = LocalDateTime.now();
        int number = 1;

        for (int daysAgo : daysAgoList) {
            LocalDate date = LocalDate.now().minusDays(daysAgo);
            int index = random.nextInt(BENEFICIARIES.length);

            PaymentTransaction t = new PaymentTransaction();
            t.setReference(String.format("TRX-%d-%05d", date.getYear(), number++));
            t.setAmount(randomAmount());
            t.setCurrency("TND");
            t.setPaymentMethod(METHODS[random.nextInt(METHODS.length)]);
            t.setPayer(PAYERS[random.nextInt(PAYERS.length)]);
            t.setBeneficiary(BENEFICIARIES[index]);
            t.setDescription(DESCRIPTIONS[index]);
            t.setTransactionDate(date);
            t.setCreatedBy(randomCreator(daysAgo, managers, amira, youssef, karim));

            LocalDateTime createdAt = date.atTime(8 + random.nextInt(9), random.nextInt(60));
            if (createdAt.isAfter(now)) {
                createdAt = now.minusMinutes(30);
            }
            t.setCreatedAt(createdAt);
            t.setUpdatedAt(createdAt);

            TransactionStatus status = randomStatus(daysAgo);
            t.setStatus(status);
            transactionRepository.save(t);

            historyRepository.save(new StatusHistory(t, null, TransactionStatus.PENDING, t.getCreatedBy(),
                    createdAt, "Transaction registered"));

            if (status != TransactionStatus.PENDING) {
                LocalDateTime changedAt = createdAt.plusHours(2 + random.nextInt(46));
                if (changedAt.isAfter(now)) {
                    changedAt = now.minusMinutes(5);
                }
                User manager = managers.get(random.nextInt(managers.size()));
                historyRepository.save(new StatusHistory(t, TransactionStatus.PENDING, status, manager,
                        changedAt, randomComment(status)));
                t.setUpdatedAt(changedAt);
                transactionRepository.save(t);
            }
        }
    }

    private BigDecimal randomAmount() {
        double value;
        if (random.nextInt(10) == 0) {
            value = 3000 + random.nextInt(6000);
        } else {
            value = 20 + random.nextInt(2500);
        }
        value += random.nextInt(100) / 100.0;
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private User randomCreator(int daysAgo, List<User> managers, User amira, User youssef, User karim) {
        int r = random.nextInt(100);
        if (r < 20) {
            return managers.get(0);
        }
        if (r < 30 && daysAgo > 60) {
            return karim; // karim is deactivated now, he only has old transactions
        }
        return r < 65 ? amira : youssef;
    }

    private TransactionStatus randomStatus(int daysAgo) {
        int r = random.nextInt(100);
        if (daysAgo <= 7) {
            // recent transactions are often still pending
            if (r < 55) return TransactionStatus.PENDING;
            if (r < 85) return TransactionStatus.SUCCESSFUL;
            if (r < 95) return TransactionStatus.FAILED;
            return TransactionStatus.CANCELLED;
        }
        if (r < 4) return TransactionStatus.PENDING;
        if (r < 74) return TransactionStatus.SUCCESSFUL;
        if (r < 89) return TransactionStatus.FAILED;
        return TransactionStatus.CANCELLED;
    }

    private String randomComment(TransactionStatus status) {
        String[] comments = switch (status) {
            case SUCCESSFUL -> SUCCESS_COMMENTS;
            case FAILED -> FAILED_COMMENTS;
            default -> CANCELLED_COMMENTS;
        };
        return comments[random.nextInt(comments.length)];
    }
}
