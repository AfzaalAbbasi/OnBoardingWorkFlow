package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.model.Customer;
import com.wallet.onboarding.onboarding.model.CustomerStatus;
import com.wallet.onboarding.onboarding.repository.CustomerRepository;
import com.wallet.onboarding.onboarding.service.WalletService;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ActivateAccountWorker {

    private final CustomerRepository customerRepository;
    private final WalletService walletService;

    @JobWorker(type = "activate-account", autoComplete = true)
    public Map<String, Object> activateAccount(@Variable String customerId) {

        log.info("Activating account for customer: {}", customerId);

        // Update customer status
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setUpdatedAt(java.time.LocalDateTime.now());
        customerRepository.save(customer);

        // Activate wallet
        walletService.activateWallet(customerId);

        return Map.of("accountActivated", true);
    }
}