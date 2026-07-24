package com.odyssey.hospitalmanagementsystem.controller;


import com.odyssey.hospitalmanagementsystem.dto.DoctorRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.DoctorResponseDTO;
import com.odyssey.hospitalmanagementsystem.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    // Feature 1 & 2 & 6
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponseDTO create(@Valid @RequestBody DoctorRequestDTO dto) {
        return doctorService.create(dto);
    }

    // Feature 3
    @GetMapping("/{id}")
    public DoctorResponseDTO getById(@PathVariable Long id) {
        return doctorService.getById(id);
    }

    // Feature 9 & 10: Pagination + multi-field sorting
    // Example: GET /api/doctors?page=0&size=5&sort=specialization,asc&sort=name,desc
    @GetMapping
    public Page<DoctorResponseDTO> getAll(Pageable pageable) {
        return doctorService.getAll(pageable);
    }

    // Feature 27: Named Query
    @GetMapping("/by-specialization/{specialization}")
    public List<DoctorResponseDTO> findBySpecialization(@PathVariable String specialization) {
        return doctorService.findBySpecialization(specialization);
    }

    // Feature 17: Custom JPQL, multiple conditions + pagination
    @GetMapping("/search")
    public Page<DoctorResponseDTO> search(@RequestParam(required = false) String specialization,
                               @RequestParam(required = false) Long departmentId,
                               Pageable pageable) {
        return doctorService.search(specialization, departmentId, pageable);
    }

    // Feature 4
    @PutMapping("/{id}")
    public DoctorResponseDTO update(@PathVariable Long id, @Valid @RequestBody DoctorRequestDTO dto) {
        return doctorService.update(id, dto);
    }

    // Feature 23: Optimistic Locking demo endpoint
    @PatchMapping("/{id}/phone")
    public DoctorResponseDTO updatePhoneWithVersionCheck(@PathVariable Long id,
                                              @RequestParam Long expectedVersion,
                                              @RequestParam String phone) {
        return doctorService.updateWithVersionCheck(id, expectedVersion, phone);
    }

    // Feature 5
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        doctorService.delete(id);
    }
}
