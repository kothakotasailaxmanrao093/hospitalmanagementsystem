package com.odyssey.hospitalmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionSummaryDTO {
    private Long prescriptionId;
    private String doctorName;
    private String patientName;
    private String diagnosis;
    private LocalDate prescriptionDate;
}
