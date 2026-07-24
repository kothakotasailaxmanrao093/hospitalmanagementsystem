package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.dto.MedicineRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.MedicineResponseDTO;
import com.odyssey.hospitalmanagementsystem.model.Medicine;
import com.odyssey.hospitalmanagementsystem.repository.MedicineRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineResponseDTO create(MedicineRequestDTO dto) {
        Medicine medicine = new Medicine();
        medicine.setName(dto.getName());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setPrice(dto.getPrice());
        medicine.setStockQuantity(dto.getStockQuantity());
        return MedicineResponseDTO.from(medicineRepository.save(medicine));
    }

    @Transactional(readOnly = true)
    public MedicineResponseDTO getById(Long id) {
        return MedicineResponseDTO.from(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public Page<MedicineResponseDTO> getAll(Pageable pageable) {
        return medicineRepository.findAll(pageable).map(MedicineResponseDTO::from);
    }

    // Feature 8: Basic JPQL
    @Transactional(readOnly = true)
    public List<MedicineResponseDTO> lowStock(int threshold) {
        return medicineRepository.findLowStock(threshold).stream()
                .map(MedicineResponseDTO::from)
                .collect(Collectors.toList());
    }

    public MedicineResponseDTO update(Long id, MedicineRequestDTO dto) {
        Medicine medicine = findEntityById(id);
        medicine.setName(dto.getName());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setPrice(dto.getPrice());
        medicine.setStockQuantity(dto.getStockQuantity());
        return MedicineResponseDTO.from(medicine);
    }

    public void delete(Long id) {
        medicineRepository.delete(findEntityById(id));
    }

    private Medicine findEntityById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Medicine not found: " + id));
    }
}
