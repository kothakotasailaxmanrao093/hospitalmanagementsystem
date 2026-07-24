package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.dto.DoctorPrescriptionReportDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionResponseDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionSummaryDTO;
import com.odyssey.hospitalmanagementsystem.model.Doctor;
import com.odyssey.hospitalmanagementsystem.model.Medicine;
import com.odyssey.hospitalmanagementsystem.model.Patient;
import com.odyssey.hospitalmanagementsystem.model.Prescription;
import com.odyssey.hospitalmanagementsystem.repository.DoctorRepository;
import com.odyssey.hospitalmanagementsystem.repository.MedicineRepository;
import com.odyssey.hospitalmanagementsystem.repository.PatientRepository;
import com.odyssey.hospitalmanagementsystem.repository.PrescriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;

    // Feature 1, 2, 6, 12: create a Prescription linking Doctor (M:1), Patient (M:1)
    // and a set of Medicines (M:N)
    // Feature 19: Transactional - if ANY medicine id is invalid, the whole operation
    // rolls back: no Prescription row is left half-saved. Try it by mixing a valid and
    // an invalid medicineId in the request body.
    @Transactional
    public PrescriptionResponseDTO create(PrescriptionRequestDTO dto) {
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found: " + dto.getDoctorId()));
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + dto.getPatientId()));

        Set<Medicine> medicines = new HashSet<>();
        for (Long medicineId : dto.getMedicineIds()) {
            Medicine medicine = medicineRepository.findById(medicineId)
                    .orElseThrow(() -> new EntityNotFoundException("Medicine not found: " + medicineId));
            // Simulate a business rule that can fail mid-transaction, demonstrating rollback:
            if (medicine.getStockQuantity() != null && medicine.getStockQuantity() <= 0) {
                throw new IllegalStateException("Medicine out of stock: " + medicine.getName()
                        + " — rolling back the whole prescription");
            }
            medicines.add(medicine);
        }

        Prescription prescription = new Prescription();
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setDiagnosis(dto.getDiagnosis());
        prescription.setNotes(dto.getNotes());
        prescription.setPrescriptionDate(LocalDate.now());
        prescription.setMedicines(medicines);

        return PrescriptionResponseDTO.from(prescriptionRepository.save(prescription));
    }

    @Transactional(readOnly = true)
    public PrescriptionResponseDTO getById(Long id) {
        return PrescriptionResponseDTO.from(findEntityById(id));
    }

    // Feature 22: Fetch Join - avoids a second query for the medicines collection
    @Transactional(readOnly = true)
    public PrescriptionResponseDTO getByIdWithMedicines(Long id) {
        Prescription p = prescriptionRepository.findByIdWithMedicines(id);
        if (p == null) throw new EntityNotFoundException("Prescription not found: " + id);
        return PrescriptionResponseDTO.from(p);
    }

    // Feature 8: Basic JPQL joining Doctor
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDTO> findByDoctor(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId).stream()
                .map(PrescriptionResponseDTO::from)
                .collect(Collectors.toList());
    }

    // Feature 17: Custom JPQL, multiple conditions
    @Transactional(readOnly = true)
    public List<PrescriptionResponseDTO> findByPatientAndDateRange(Long patientId, LocalDate start, LocalDate end) {
        return prescriptionRepository.findByPatientAndDateRange(patientId, start, end).stream()
                .map(PrescriptionResponseDTO::from)
                .collect(Collectors.toList());
    }

    // Feature 18: DTO Projection + Feature 9/10 pagination & sorting
    @Transactional(readOnly = true)
    public Page<PrescriptionSummaryDTO> getSummaries(Pageable pageable) {
        return prescriptionRepository.findSummaries(pageable);
    }

    // Feature 30: Reporting
    @Transactional(readOnly = true)
    public Page<DoctorPrescriptionReportDTO> generateReport(Pageable pageable) {
        return prescriptionRepository.generateDoctorPrescriptionReport(pageable);
    }

    public void delete(Long id) {
        prescriptionRepository.delete(findEntityById(id));
    }

    private Prescription findEntityById(Long id) {
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found: " + id));
    }
}
