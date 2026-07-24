package com.odyssey.hospitalmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorPrescriptionReportDTO {
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private String departmentName;
    private Long totalPrescriptions;
}
