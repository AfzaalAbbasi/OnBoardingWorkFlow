package com.wallet.onboarding.onboarding.repository;

import com.wallet.onboarding.onboarding.model.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findByCustomerIdAndVerifiedFalse(String customerId);
}
