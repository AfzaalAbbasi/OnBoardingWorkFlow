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
@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class KycController {

    private final KycService kycService;
    private final ZeebeClient zeebeClient;
    private final KycDocumentRepository kycRepository;

    @GetMapping("/pending-reviews")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPendingReviews() {

        log.info("Getting pending KYC reviews");

        try {
            // In Camunda 8, you would query Tasklist API for pending tasks
            // For now, query from database
            var pendingKycs = kycRepository.findAll().stream()
                    .filter(kyc -> kyc.getStatus() == KycStatus.PENDING)
                    .map(kyc -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("customerId", kyc.getCustomerId());
                        map.put("documentNumber", kyc.getDocumentNumber());
                        map.put("submittedAt", kyc.getSubmittedAt());
                        return map;
                    })
                    .toList();

            Map<String, Object> result = new HashMap<>();
            result.put("pendingReviews", pendingKycs);
            result.put("count", pendingKycs.size());

            return ResponseEntity.ok(
                ApiResponse.success(result, "Pending reviews retrieved successfully")
            );
        } catch (Exception e) {
            log.error("Error getting pending reviews", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get pending reviews: " + e.getMessage()));
        }
    }

    @PostMapping("/review")
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitKycReview(
            @Valid @RequestBody KycReviewRequest request) {

        log.info("Submitting KYC review for customer: {}", request.getCustomerId());

        try {
            // Update KYC status in database
            if ("APPROVED".equals(request.getDecision())) {
                kycService.approveKyc(request.getCustomerId(), request.getReviewerComments());
            } else {
                kycService.rejectKyc(request.getCustomerId(), request.getReviewerComments());
            }

            // Publish message to complete manual review task
            Map<String, Object> variables = new HashMap<>();
            variables.put("reviewDecision", request.getDecision());
            variables.put("reviewerComments", request.getReviewerComments());
            variables.put("reviewerId", request.getReviewerId());

            PublishMessageResponse response = zeebeClient.newPublishMessageCommand()
                    .messageName("kyc-review-complete")
                    .correlationKey(request.getCustomerId())
                    .variables(variables)
                    .send()
                    .join();

            Map<String, Object> result = new HashMap<>();
            result.put("customerId", request.getCustomerId());
            result.put("decision", request.getDecision());
            result.put("messageKey", response.getMessageKey());

            return ResponseEntity.ok(
                ApiResponse.success(result, "KYC review submitted successfully")
            );
        } catch (Exception e) {
            log.error("Error submitting KYC review", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to submit review: " + e.getMessage()));
        }
    }
}

