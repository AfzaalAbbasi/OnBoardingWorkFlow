package com.wallet.onboarding.onboarding.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerStatusResponse {
    private String customerId;
    private String customerStatus;
    private String walletNumber;
    private String walletStatus;
    private String kycStatus;
    private String processInstanceId;
    private Boolean isComplete;
}