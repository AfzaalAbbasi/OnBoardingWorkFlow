package com.wallet.onboarding.onboarding.controller;
import com.wallet.onboarding.onboarding.dto.*;
import com.wallet.onboarding.onboarding.model.*;
import com.wallet.onboarding.onboarding.repository.*;
import com.wallet.onboarding.onboarding.service.*;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.PublishMessageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// ============================================================================
// Onboarding Controller
// ============================================================================
@RestController
@RequestMapping("/api/onboarding")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class OnboardingController {

    private final OnboardingService onboardingService;
    private final CustomerRepository customerRepository;
    private final WalletRepository walletRepository;
    private final KycDocumentRepository kycRepository;
    private final ZeebeClient zeebeClient;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<OnboardingResponse>> startOnboarding(
            @Valid @RequestBody OnBoardingRequest request) {

        log.info("Starting onboarding for: {}", request.getEmail());

        try {
            OnboardingResponse response = onboardingService.startOnboarding(request);
            return ResponseEntity.ok(
                ApiResponse.success(response, "Onboarding process started successfully")
            );
        } catch (Exception e) {
            log.error("Error starting onboarding", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to start onboarding: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyOtp(
            @Valid @RequestBody OtpVerificationRequest request) {

        log.info("Verifying OTP for customer: {}", request.getCustomerId());

        try {
            // In Camunda 8, complete user tasks by publishing messages
            Map<String, Object> variables = new HashMap<>();
            variables.put("otpCode", request.getOtp());

            // Publish message to trigger OTP verification
            PublishMessageResponse response = zeebeClient.newPublishMessageCommand()
                    .messageName("otp-submitted")
                    .correlationKey(request.getCustomerId())
                    .variables(variables)
                    .send()
                    .join();

            Map<String, Object> result = new HashMap<>();
            result.put("customerId", request.getCustomerId());
            result.put("messageKey", response.getMessageKey());

            return ResponseEntity.ok(
                ApiResponse.success(result, "OTP verification submitted")
            );
        } catch (Exception e) {
            log.error("Error verifying OTP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to verify OTP: " + e.getMessage()));
        }
    }

    @PostMapping("/setup-pin")
    public ResponseEntity<ApiResponse<Map<String, Object>>> setupPin(
            @Valid @RequestBody PinSetupRequest request) {

        log.info("Setting up PIN for customer: {}", request.getCustomerId());

        try {
            // Validate PIN confirmation
            if (!request.getPin().equals(request.getConfirmPin())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("PIN and confirmation do not match"));
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("walletPin", request.getPin());

            // Publish message to complete PIN setup
            PublishMessageResponse response = zeebeClient.newPublishMessageCommand()
                    .messageName("pin-setup-complete")
                    .correlationKey(request.getCustomerId())
                    .variables(variables)
                    .send()
                    .join();

            Map<String, Object> result = new HashMap<>();
            result.put("customerId", request.getCustomerId());
            result.put("messageKey", response.getMessageKey());

            return ResponseEntity.ok(
                ApiResponse.success(result, "PIN setup completed")
            );
        } catch (Exception e) {
            log.error("Error setting up PIN", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to setup PIN: " + e.getMessage()));
        }
    }

    @GetMapping("/status/{customerId}")
    public ResponseEntity<ApiResponse<CustomerStatusResponse>> getStatus(
            @PathVariable String customerId) {

        log.info("Getting status for customer: {}", customerId);

        try {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            CustomerStatusResponse status = CustomerStatusResponse.builder()
                    .customerId(customerId)
                    .customerStatus(customer.getStatus().toString())
                    .build();

            // Get wallet info if exists
            walletRepository.findByCustomerId(customerId).ifPresent(wallet -> {
                status.setWalletNumber(wallet.getWalletNumber());
                status.setWalletStatus(wallet.getStatus().toString());
            });

            // Get KYC status if exists
            kycRepository.findByCustomerId(customerId).ifPresent(kyc -> {
                status.setKycStatus(kyc.getStatus().toString());
            });

            status.setIsComplete(customer.getStatus() == CustomerStatus.ACTIVE);

            return ResponseEntity.ok(
                ApiResponse.success(status, "Status retrieved successfully")
            );
        } catch (Exception e) {
            log.error("Error getting status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get status: " + e.getMessage()));
        }
    }

    @PostMapping("/resend-otp/{customerId}")
    public ResponseEntity<ApiResponse<String>> resendOtp(@PathVariable String customerId) {

        log.info("Resending OTP for customer: {}", customerId);

        try {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            // TODO: Implement OTP resend logic

            return ResponseEntity.ok(
                ApiResponse.success(customerId, "OTP resent successfully")
            );
        } catch (Exception e) {
            log.error("Error resending OTP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to resend OTP: " + e.getMessage()));
        }
    }
}
