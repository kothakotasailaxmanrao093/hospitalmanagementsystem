package com.odyssey.hospitalmanagementsystem.controller;

import com.odyssey.hospitalmanagementsystem.dto.DoctorPrescriptionReportDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionResponseDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionSummaryDTO;
import com.odyssey.hospitalmanagementsystem.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    // Feature 1, 2, 6, 12, 19 (create + many-to-one x2 + many-to-many + transactional rollback)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionResponseDTO create(@Valid @RequestBody PrescriptionRequestDTO dto) {
        return prescriptionService.create(dto);
    }

    @GetMapping("/{id}")
    public PrescriptionResponseDTO getById(@PathVariable Long id) {
        return prescriptionService.getById(id);
    }

    // Feature 22: Fetch Join
    @GetMapping("/{id}/with-medicines")
    public PrescriptionResponseDTO getByIdWithMedicines(@PathVariable Long id) {
        return prescriptionService.getByIdWithMedicines(id);
    }

    // Feature 8: Basic JPQL
    @GetMapping("/by-doctor/{doctorId}")
    public List<PrescriptionResponseDTO> byDoctor(@PathVariable Long doctorId) {
        return prescriptionService.findByDoctor(doctorId);
    }

    // Feature 17: Custom JPQL with multiple conditions
    @GetMapping("/by-patient/{patientId}")
    public List<PrescriptionResponseDTO> byPatientAndDateRange(
            @PathVariable Long patientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return prescriptionService.findByPatientAndDateRange(patientId, start, end);
    }

    // Feature 18: DTO Projection + pagination/sorting
    @GetMapping("/summaries")
    public Page<PrescriptionSummaryDTO> summaries(Pageable pageable) {
        return prescriptionService.getSummaries(pageable);
    }

    // Feature 30: Reporting
    @GetMapping("/report/by-doctor")
    public Page<DoctorPrescriptionReportDTO> report(Pageable pageable) {
        return prescriptionService.generateReport(pageable);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        prescriptionService.delete(id);
    }
}
