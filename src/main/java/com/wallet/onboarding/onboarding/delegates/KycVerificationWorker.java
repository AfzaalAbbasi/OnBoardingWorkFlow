package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.model.KycStatus;
import com.wallet.onboarding.onboarding.service.KycService;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class KycVerificationWorker {

    private final KycService kycService;

    @JobWorker(type = "kyc-verification", autoComplete = true)
    public Map<String, Object> performKycVerification(
            @Variable String customerId,
            @Variable String nationalId,
            @Variable String firstName,
            @Variable String lastName) {

        log.info("Starting KYC verification for customer: {}", customerId);

        KycStatus status = kycService.performKycVerification(
                customerId, nationalId, firstName, lastName
        );

        return Map.of("kycStatus", status.toString());
    }
}