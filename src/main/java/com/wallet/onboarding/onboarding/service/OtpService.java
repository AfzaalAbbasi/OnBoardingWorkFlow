package com.wallet.onboarding.onboarding.service;

import com.wallet.onboarding.onboarding.model.OtpVerification;
import com.wallet.onboarding.onboarding.repository.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

// ============================================================================
// OTP Service
// ============================================================================
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final NotificationService notificationService;

    @Value("${wallet.onboarding.otp.expiry-minutes:5}")
    private Integer otpExpiryMinutes;

    @Value("${wallet.onboarding.otp.length:6}")
    private Integer otpLength;

    @Transactional
    public String generateAndSendOtp(String customerId, String phoneNumber, String email) {
        String otp = generateOtp();

        OtpVerification otpVerification = OtpVerification.builder()
                .customerId(customerId)
                .otpCode(otp)
                .expiryTime(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .retryCount(0)
                .verified(false)
                .createdAt(LocalDateTime.now())
                .build();

        otpRepository.save(otpVerification);

        notificationService.sendOtpViaSms(phoneNumber, otp);
        notificationService.sendOtpViaEmail(email, otp);

        log.info("OTP generated and sent for customer: {}", customerId);
        return otp;
    }

    @Transactional
    public boolean verifyOtp(String customerId, String otp) {
        Optional<OtpVerification> verification =
                otpRepository.findByCustomerIdAndVerifiedFalse(customerId);

        if (verification.isEmpty()) {
            log.warn("No pending OTP verification found for customer: {}", customerId);
            return false;
        }

        OtpVerification otpRecord = verification.get();

        if (otpRecord.getExpiryTime().isBefore(LocalDateTime.now())) {
            log.warn("OTP expired for customer: {}", customerId);
            return false;
        }

        if (otpRecord.getOtpCode().equals(otp)) {
            otpRecord.setVerified(true);
            otpRepository.save(otpRecord);
            log.info("OTP verified successfully for customer: {}", customerId);
            return true;
        }

        otpRecord.setRetryCount(otpRecord.getRetryCount() + 1);
        otpRepository.save(otpRecord);
        log.warn("Invalid OTP attempt for customer: {}", customerId);

        return false;
    }

    private String generateOtp() {
        int max = (int) Math.pow(10, otpLength) - 1;
        int otp = new Random().nextInt(max);
        return String.format("%0" + otpLength + "d", otp);
    }
}
