package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.service.NotificationService;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class SendWelcomeEmailWorker {

    private final NotificationService notificationService;

    @JobWorker(type = "send-welcome-email", autoComplete = true)
    public Map<String, Object> sendWelcomeEmail(
            @Variable String email,
            @Variable String firstName,
            @Variable String walletNumber) {

        log.info("Sending welcome email to: {}", email);

        notificationService.sendWelcomeEmail(email, firstName, walletNumber);

        return Map.of("welcomeEmailSent", true);
    }
}
