package com.wallet.onboarding.onboarding.service;
import com.wallet.onboarding.onboarding.model.Wallet;
import com.wallet.onboarding.onboarding.model.WalletStatus;
import com.wallet.onboarding.onboarding.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private final WalletRepository walletRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public Wallet createWallet(String customerId) {
        String walletNumber = generateWalletNumber();

        Wallet wallet = Wallet.builder()
                .id(UUID.randomUUID().toString())
                .walletNumber(walletNumber)
                .customerId(customerId)
                .balance(0.0)
                .status(WalletStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        wallet = walletRepository.save(wallet);

        log.info("Wallet created for customer: {} with number: {}",
                customerId, walletNumber);

        return wallet;
    }

    @Transactional
    public void setupPin(String customerId, String pin) {
        Wallet wallet = walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        String encryptedPin = passwordEncoder.encode(pin);
        wallet.setPinHash(encryptedPin);

        walletRepository.save(wallet);
        log.info("PIN setup completed for customer: {}", customerId);
    }

    @Transactional
    public void activateWallet(String customerId) {
        Wallet wallet = walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setStatus(WalletStatus.ACTIVE);
        walletRepository.save(wallet);

        log.info("Wallet activated for customer: {}", customerId);
    }

    private String generateWalletNumber() {
        return "WLT" + System.currentTimeMillis() +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Wallet getWalletByCustomerId(String customerId) {
        return walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }
}
