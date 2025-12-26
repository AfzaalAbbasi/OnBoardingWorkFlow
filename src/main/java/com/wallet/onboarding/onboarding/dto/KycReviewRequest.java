package com.wallet.onboarding.onboarding.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycReviewRequest {
    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Decision is required")
    private String decision; // APPROVED or REJECTED

    private String reviewerComments;

    @NotBlank(message = "Reviewer ID is required")
    private String reviewerId;
}
