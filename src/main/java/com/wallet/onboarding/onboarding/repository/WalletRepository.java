package com.wallet.onboarding.onboarding.repository;

import com.wallet.onboarding.onboarding.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, String> {
    Optional<Wallet> findByCustomerId(String customerId);
}
