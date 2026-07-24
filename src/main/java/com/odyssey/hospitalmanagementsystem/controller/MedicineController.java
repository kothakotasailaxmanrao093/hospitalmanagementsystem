package com.odyssey.hospitalmanagementsystem.controller;

import com.odyssey.hospitalmanagementsystem.dto.MedicineRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.MedicineResponseDTO;
import com.odyssey.hospitalmanagementsystem.service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineResponseDTO create(@Valid @RequestBody MedicineRequestDTO dto) {
        return medicineService.create(dto);
    }

    @GetMapping("/{id}")
    public MedicineResponseDTO getById(@PathVariable Long id) {
        return medicineService.getById(id);
    }

    @GetMapping
    public Page<MedicineResponseDTO> getAll(Pageable pageable) {
        return medicineService.getAll(pageable);
    }

    // Feature 8: Basic JPQL
    @GetMapping("/low-stock")
    public List<MedicineResponseDTO> lowStock(@RequestParam(defaultValue = "10") int threshold) {
        return medicineService.lowStock(threshold);
    }

    @PutMapping("/{id}")
    public MedicineResponseDTO update(@PathVariable Long id, @Valid @RequestBody MedicineRequestDTO dto) {
        return medicineService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        medicineService.delete(id);
    }
}
