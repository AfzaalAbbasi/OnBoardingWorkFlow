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
public class SendOtpWorker {

    private final OtpService otpService;

    @JobWorker(type = "send-otp", autoComplete = true)
    public Map<String, Object> sendOtp(
            @Variable String customerId,
            @Variable String phoneNumber,
            @Variable String email) {

        log.info("Sending OTP to customer: {}", customerId);

        String otp = otpService.generateAndSendOtp(customerId, phoneNumber, email);

        Map<String, Object> result = new HashMap<>();
        result.put("otpSent", true);
        // For testing only - remove in production
        result.put("otpCodeForTesting", otp);

        return result;
    }
}