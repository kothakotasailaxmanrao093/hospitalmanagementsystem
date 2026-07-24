package com.odyssey.hospitalmanagementsystem.dto;

import com.odyssey.hospitalmanagementsystem.model.Medicine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineResponseDTO {

    private Long id;
    private String name;
    private String manufacturer;
    private Double price;
    private Integer stockQuantity;
    private Long version;

    public static MedicineResponseDTO from(Medicine medicine) {
        if (medicine == null) {
            return null;
        }
        MedicineResponseDTO dto = new MedicineResponseDTO();
        dto.setId(medicine.getId());
        dto.setName(medicine.getName());
        dto.setManufacturer(medicine.getManufacturer());
        dto.setPrice(medicine.getPrice());
        dto.setStockQuantity(medicine.getStockQuantity());
        dto.setVersion(medicine.getVersion());
        return dto;
    }
}
