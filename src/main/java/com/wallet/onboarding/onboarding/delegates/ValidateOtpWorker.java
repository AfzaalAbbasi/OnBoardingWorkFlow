package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.service.OtpService;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ValidateOtpWorker {

    private final OtpService otpService;

    @JobWorker(type = "validate-otp", autoComplete = true)
    public Map<String, Object> validateOtp(
            @Variable String customerId,
            @Variable String otpCode,
            @Variable(name = "otpRetryCount", value = "0") Integer retryCount) {

        log.info("Validating OTP for customer: {}", customerId);

        boolean valid = otpService.verifyOtp(customerId, otpCode);

        if (!valid) {
            retryCount++;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("otpValid", valid);
        result.put("otpRetryCount", retryCount);

        return result;
    }
}
