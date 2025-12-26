package com.wallet.onboarding.onboarding.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PinSetupRequest {
    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "PIN is required")
    @Size(min = 4, max = 6, message = "PIN must be between 4 and 6 digits")
    @Pattern(regexp = "\\d+", message = "PIN must contain only digits")
    private String pin;

    @NotBlank(message = "PIN confirmation is required")
    private String confirmPin;
}