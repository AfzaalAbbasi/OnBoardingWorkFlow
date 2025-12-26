package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.model.Customer;
import com.wallet.onboarding.onboarding.model.CustomerStatus;
import com.wallet.onboarding.onboarding.repository.CustomerRepository;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// ============================================================================
// Worker 1: Validate Basic Info
// ============================================================================
@Component
@RequiredArgsConstructor
@Slf4j
public class ValidateBasicInfoWorker {

    private final CustomerRepository customerRepository;

    @JobWorker(type = "validate-basic-info", autoComplete = true)
    public Map<String, Object> validateBasicInfo(
            @Variable String email,
            @Variable String phoneNumber,
            @Variable String customerId) {

        log.info("Validating basic info for customer: {}", customerId);

        boolean emailExists = customerRepository.findByEmail(email)
                .filter(c -> !c.getId().equals(customerId))
                .isPresent();

        boolean phoneExists = customerRepository.findByPhoneNumber(phoneNumber)
                .filter(c -> !c.getId().equals(customerId))
                .isPresent();

        boolean valid = !emailExists && !phoneExists;

        log.info("Basic info validation result for {}: {}", customerId, valid);

        return Map.of("basicInfoValid", valid);
    }
}
