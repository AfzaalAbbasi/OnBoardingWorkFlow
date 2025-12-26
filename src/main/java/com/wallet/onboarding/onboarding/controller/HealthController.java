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
// Health Check Controller
// ============================================================================
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final ZeebeClient zeebeClient;

    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", java.time.LocalDateTime.now());

        try {
            // Check Zeebe connection
            zeebeClient.newTopologyRequest().send().join();
            health.put("zeebe", "CONNECTED");
        } catch (Exception e) {
            health.put("zeebe", "DISCONNECTED");
            health.put("error", e.getMessage());
        }

        return ResponseEntity.ok(health);
    }
}
