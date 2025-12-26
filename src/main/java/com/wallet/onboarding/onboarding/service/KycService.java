package com.wallet.onboarding.onboarding.service;

import com.wallet.onboarding.onboarding.model.KycDocument;
import com.wallet.onboarding.onboarding.model.KycStatus;
import com.wallet.onboarding.onboarding.repository.KycDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

// ============================================================================
// KYC Service
// ============================================================================
@Service
@RequiredArgsConstructor
@Slf4j
public class KycService {

    private final KycDocumentRepository kycRepository;

    @Value("${wallet.onboarding.kyc.manual-review.threshold-score:70}")
    private Integer manualReviewThreshold;

    @Transactional
    public KycStatus performKycVerification(String customerId, String nationalId,
                                            String firstName, String lastName) {
        log.info("Starting KYC verification for customer: {}", customerId);

        try {
            KycStatus status = simulateKycCheck(nationalId);

            KycDocument kycDoc = KycDocument.builder()
                    .id(UUID.randomUUID().toString())
                    .customerId(customerId)
                    .status(status)
                    .documentType("NATIONAL_ID")
                    .documentNumber(nationalId)
                    .submittedAt(LocalDateTime.now())
                    .build();

            kycRepository.save(kycDoc);

            log.info("KYC verification completed for customer: {} with status: {}",
                    customerId, status);

            return status;

        } catch (Exception e) {
            log.error("KYC verification failed for customer: {}", customerId, e);

            KycDocument kycDoc = KycDocument.builder()
                    .id(UUID.randomUUID().toString())
                    .customerId(customerId)
                    .status(KycStatus.PENDING)
                    .documentType("NATIONAL_ID")
                    .documentNumber(nationalId)
                    .reviewerComments("Automatic verification failed: " + e.getMessage())
                    .submittedAt(LocalDateTime.now())
                    .build();

            kycRepository.save(kycDoc);

            return KycStatus.PENDING;
        }
    }

    private KycStatus simulateKycCheck(String nationalId) {
        if (nationalId == null || nationalId.length() < 10) {
            return KycStatus.REJECTED;
        }

        int score = 75 + (nationalId.length() % 20);

        if (score >= 90) {
            return KycStatus.APPROVED;
        } else if (score >= manualReviewThreshold) {
            return KycStatus.PENDING;
        } else {
            return KycStatus.REJECTED;
        }
    }

    @Transactional
    public void approveKyc(String customerId, String reviewerComments) {
        KycDocument kycDoc = kycRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("KYC document not found"));

        kycDoc.setStatus(KycStatus.APPROVED);
        kycDoc.setReviewerComments(reviewerComments);
        kycDoc.setReviewedAt(LocalDateTime.now());

        kycRepository.save(kycDoc);
        log.info("KYC approved for customer: {}", customerId);
    }

    @Transactional
    public void rejectKyc(String customerId, String reviewerComments) {
        KycDocument kycDoc = kycRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("KYC document not found"));

        kycDoc.setStatus(KycStatus.REJECTED);
        kycDoc.setReviewerComments(reviewerComments);
        kycDoc.setReviewedAt(LocalDateTime.now());

        kycRepository.save(kycDoc);
        log.info("KYC rejected for customer: {}", customerId);
    }
}
