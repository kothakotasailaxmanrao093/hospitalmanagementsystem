package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Doctor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponseDTO {

    private Long id;
    private String name;
    private String specialization;
    private String email;
    private String phone;
    private Long departmentId;
    private String departmentName;
    private Long version;

    public static DoctorResponseDTO from(Doctor doctor) {
        if (doctor == null) {
            return null;
        }
        DoctorResponseDTO dto = new DoctorResponseDTO();
        dto.setId(doctor.getId());
        dto.setName(doctor.getName());
        dto.setSpecialization(doctor.getSpecialization());
        dto.setEmail(doctor.getEmail());
        dto.setPhone(doctor.getPhone());
        if (doctor.getDepartment() != null) {
            dto.setDepartmentId(doctor.getDepartment().getId());
            dto.setDepartmentName(doctor.getDepartment().getName());
        }
        dto.setVersion(doctor.getVersion());
        return dto;
    }
}
