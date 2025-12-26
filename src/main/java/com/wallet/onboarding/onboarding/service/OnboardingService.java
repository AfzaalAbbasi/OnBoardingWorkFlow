package com.wallet.onboarding.onboarding.service;

import com.wallet.onboarding.onboarding.dto.*;
import com.wallet.onboarding.onboarding.model.*;
import com.wallet.onboarding.onboarding.repository.*;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

// ============================================================================
// Onboarding Service
// ============================================================================
@Service
@RequiredArgsConstructor
@Slf4j
public class OnboardingService {

    private final ZeebeClient zeebeClient;
    private final CustomerRepository customerRepository;

    @Transactional
    public OnboardingResponse startOnboarding(OnBoardingRequest request) {
        // Create customer with UUID
        Customer customer = Customer.builder()
                .id(UUID.randomUUID().toString())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .nationalId(request.getNationalId())
                .status(CustomerStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        customer = customerRepository.save(customer);

        // Prepare process variables
        Map<String, Object> variables = new HashMap<>();
        variables.put("customerId", customer.getId());
        variables.put("email", customer.getEmail());
        variables.put("phoneNumber", customer.getPhoneNumber());
        variables.put("firstName", customer.getFirstName());
        variables.put("lastName", customer.getLastName());
        variables.put("nationalId", customer.getNationalId());
        variables.put("otpRetryCount", 0);

        // Start Camunda 8 process instance
        ProcessInstanceEvent processInstance = zeebeClient
                .newCreateInstanceCommand()
                .bpmnProcessId("customer-onboarding-process")
                .latestVersion()
                .variables(variables)
                .send()
                .join();

        log.info("Started onboarding process for customer: {}, processKey: {}",
                customer.getId(), processInstance.getProcessInstanceKey());

        return OnboardingResponse.builder()
                .customerId(customer.getId())
                .processInstanceId(String.valueOf(processInstance.getProcessInstanceKey()))
                .status("STARTED")
                .message("Onboarding process initiated successfully")
                .build();
    }
}


