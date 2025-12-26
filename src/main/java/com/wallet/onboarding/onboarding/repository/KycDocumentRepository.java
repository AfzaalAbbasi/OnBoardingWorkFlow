package com.wallet.onboarding.onboarding.repository;

import com.wallet.onboarding.onboarding.model.KycDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KycDocumentRepository extends JpaRepository<KycDocument, String> {
    Optional<KycDocument> findByCustomerId(String customerId);
}
