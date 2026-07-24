package com.odyssey.hospitalmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceRequestDTO {

    @NotBlank(message = "Provider name is required")
    private String provider;

    @NotBlank(message = "Policy number is required")
    private String policyNumber;

    @Positive(message = "Coverage amount must be positive")
    private Double coverageAmount;

    private LocalDate expiryDate;
}
