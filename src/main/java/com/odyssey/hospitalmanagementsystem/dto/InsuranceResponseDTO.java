package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Insurance;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceResponseDTO {

    private Long id;
    private String provider;
    private String policyNumber;
    private Double coverageAmount;
    private LocalDate expiryDate;
    private Long version;

    public static InsuranceResponseDTO from(Insurance insurance) {
        if (insurance == null) {
            return null;
        }
        InsuranceResponseDTO dto = new InsuranceResponseDTO();
        dto.setId(insurance.getId());
        dto.setProvider(insurance.getProvider());
        dto.setPolicyNumber(insurance.getPolicyNumber());
        dto.setCoverageAmount(insurance.getCoverageAmount());
        dto.setExpiryDate(insurance.getExpiryDate());
        dto.setVersion(insurance.getVersion());
        return dto;
    }
}
