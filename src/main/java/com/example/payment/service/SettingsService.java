package com.example.payment.service;

import com.example.payment.entity.AppSetting;
import com.example.payment.entity.PaymentMethod;
import com.example.payment.repository.AppSettingRepository;
import com.example.payment.repository.PaymentMethodRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SettingsService {

    public static final String CURRENCY_KEY = "currency";

    private final AppSettingRepository settingRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final String defaultCurrency;

    public SettingsService(AppSettingRepository settingRepository,
                           PaymentMethodRepository paymentMethodRepository,
                           @Value("${app.default-currency:TND}") String defaultCurrency) {
        this.settingRepository = settingRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.defaultCurrency = defaultCurrency;
    }

    public String getCurrency() {
        return settingRepository.findById(CURRENCY_KEY)
                .map(AppSetting::getValue)
                .orElse(defaultCurrency);
    }

    @Transactional
    public void updateCurrency(String currency) {
        String code = currency == null ? "" : currency.trim().toUpperCase();
        if (!code.matches("[A-Z]{3}")) {
            throw new BusinessException("The currency must be a 3 letter code, for example TND, EUR or USD.");
        }
        settingRepository.save(new AppSetting(CURRENCY_KEY, code));
    }

    public List<PaymentMethod> getActivePaymentMethods() {
        return paymentMethodRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<PaymentMethod> getAllPaymentMethods() {
        return paymentMethodRepository.findAllByOrderByNameAsc();
    }

    public boolean isActivePaymentMethod(String name) {
        if (name == null) {
            return false;
        }
        return paymentMethodRepository.findByNameIgnoreCase(name.trim())
                .map(PaymentMethod::isActive)
                .orElse(false);
    }

    @Transactional
    public void addPaymentMethod(String name) {
        String value = name == null ? "" : name.trim();
        if (value.length() < 2 || value.length() > 50) {
            throw new BusinessException("The payment method name must have between 2 and 50 characters.");
        }
        if (paymentMethodRepository.findByNameIgnoreCase(value).isPresent()) {
            throw new BusinessException("This payment method already exists.");
        }
        paymentMethodRepository.save(new PaymentMethod(value, true));
    }

    @Transactional
    public PaymentMethod togglePaymentMethod(Long id) {
        PaymentMethod method = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Payment method not found."));
        method.setActive(!method.isActive());
        return paymentMethodRepository.save(method);
    }
}
