package com.odyssey.hospitalmanagementsystem.controller;

import com.odyssey.hospitalmanagementsystem.dto.InsuranceRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PatientRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PatientResponseDTO;
import com.odyssey.hospitalmanagementsystem.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponseDTO create(@Valid @RequestBody PatientRequestDTO dto) {
        return patientService.create(dto);
    }

    @GetMapping("/{id}")
    public PatientResponseDTO getById(@PathVariable Long id) {
        return patientService.getById(id);
    }

    // Feature 9 & 10: Pagination + Sorting. e.g. GET /api/patients?page=0&size=5&sort=name,asc&name=john
    @GetMapping
    public Page<PatientResponseDTO> getAll(@RequestParam(required = false) String name, Pageable pageable) {
        return patientService.getAll(name, pageable);
    }

    // Feature 11, 13, 14: attach Insurance (One-to-One, Cascade, Orphan Removal)
    @PostMapping("/{id}/insurance")
    public PatientResponseDTO attachInsurance(@PathVariable Long id, @Valid @RequestBody InsuranceRequestDTO dto) {
        return patientService.attachInsurance(id, dto);
    }

    @PutMapping("/{id}")
    public PatientResponseDTO update(@PathVariable Long id, @Valid @RequestBody PatientRequestDTO dto) {
        return patientService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        patientService.delete(id);
    }
}
