package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Prescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponseDTO {

    private Long id;
    private String diagnosis;
    private LocalDate prescriptionDate;
    private String notes;
    private Long doctorId;
    private String doctorName;
    private Long patientId;
    private String patientName;
    private List<MedicineResponseDTO> medicines;
    private Long version;

    public static PrescriptionResponseDTO from(Prescription prescription) {
        if (prescription == null) {
            return null;
        }
        PrescriptionResponseDTO dto = new PrescriptionResponseDTO();
        dto.setId(prescription.getId());
        dto.setDiagnosis(prescription.getDiagnosis());
        dto.setPrescriptionDate(prescription.getPrescriptionDate());
        dto.setNotes(prescription.getNotes());
        if (prescription.getDoctor() != null) {
            dto.setDoctorId(prescription.getDoctor().getId());
            dto.setDoctorName(prescription.getDoctor().getName());
        }
        if (prescription.getPatient() != null) {
            dto.setPatientId(prescription.getPatient().getId());
            dto.setPatientName(prescription.getPatient().getName());
        }
        dto.setMedicines(prescription.getMedicines().stream()
                .map(MedicineResponseDTO::from)
                .collect(Collectors.toList()));
        dto.setVersion(prescription.getVersion());
        return dto;
    }
}
