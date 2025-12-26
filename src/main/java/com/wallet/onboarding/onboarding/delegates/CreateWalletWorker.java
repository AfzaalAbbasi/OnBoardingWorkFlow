package com.wallet.onboarding.onboarding.delegates;

import com.wallet.onboarding.onboarding.model.Wallet;
import com.wallet.onboarding.onboarding.service.WalletService;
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
public class CreateWalletWorker {

    private final WalletService walletService;

    @JobWorker(type = "create-wallet", autoComplete = true)
    public Map<String, Object> createWallet(@Variable String customerId) {

        log.info("Creating wallet for customer: {}", customerId);

        Wallet wallet = walletService.createWallet(customerId);

        Map<String, Object> result = new HashMap<>();
        result.put("walletId", wallet.getId());
        result.put("walletNumber", wallet.getWalletNumber());

        return result;
    }
}