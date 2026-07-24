package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Patient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDTO {

    private Long id;
    private String name;
    private LocalDate dateOfBirth;
    private String gender;
    private String phone;
    private String address;
    private InsuranceResponseDTO insurance;
    private Long version;

    public static PatientResponseDTO from(Patient patient) {
        if (patient == null) {
            return null;
        }
        PatientResponseDTO dto = new PatientResponseDTO();
        dto.setId(patient.getId());
        dto.setName(patient.getName());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setGender(patient.getGender());
        dto.setPhone(patient.getPhone());
        dto.setAddress(patient.getAddress());
        dto.setInsurance(InsuranceResponseDTO.from(patient.getInsurance()));
        dto.setVersion(patient.getVersion());
        return dto;
    }
}
