package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Department;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponseDTO {

    private Long id;
    private String name;
    private String location;
    private Long version;

    public static DepartmentResponseDTO from(Department department) {
        if (department == null) {
            return null;
        }
        DepartmentResponseDTO dto = new DepartmentResponseDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setLocation(department.getLocation());
        dto.setVersion(department.getVersion());
        return dto;
    }
}
