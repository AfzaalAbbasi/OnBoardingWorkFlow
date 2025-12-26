package com.wallet.onboarding.onboarding.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// ============================================================================
// Notification Service
// ============================================================================
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    @Value("${wallet.onboarding.notification.email.from:noreply@wallet.com}")
    private String emailFrom;

    @Value("${wallet.onboarding.notification.email.enabled:true}")
    private Boolean emailEnabled;

    @Value("${wallet.onboarding.notification.sms.enabled:false}")
    private Boolean smsEnabled;

    public void sendOtpViaEmail(String email, String otp) {
        if (!emailEnabled) {
            log.info("Email notification disabled. OTP for {}: {}", email, otp);
            return;
        }

        log.info("Sending OTP via email to: {}, OTP: {}", email, otp);
        // TODO: Implement actual email sending
    }

    public void sendOtpViaSms(String phoneNumber, String otp) {
        if (!smsEnabled) {
            log.info("SMS notification disabled. OTP for {}: {}", phoneNumber, otp);
            return;
        }

        log.info("Sending OTP via SMS to: {}, OTP: {}", phoneNumber, otp);
        // TODO: Implement actual SMS sending
    }

    public void sendWelcomeEmail(String email, String firstName, String walletNumber) {
        if (!emailEnabled) {
            log.info("Email notification disabled. Welcome email for: {}", email);
            return;
        }

        log.info("Sending welcome email to: {}, Wallet: {}", email, walletNumber);
        // TODO: Implement actual email sending
    }
}
