package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.dto.InsuranceRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PatientRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.PatientResponseDTO;
import com.odyssey.hospitalmanagementsystem.exception.DuplicateResourceException;
import com.odyssey.hospitalmanagementsystem.model.Insurance;
import com.odyssey.hospitalmanagementsystem.model.Patient;
import com.odyssey.hospitalmanagementsystem.repository.InsuranceRepository;
import com.odyssey.hospitalmanagementsystem.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final InsuranceRepository insuranceRepository;

    // Feature 1 & 2
    public PatientResponseDTO create(PatientRequestDTO dto) {
        assertPhoneAvailable(dto.getPhone(), null);
        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        return PatientResponseDTO.from(patientRepository.save(patient));
    }

    // Feature 3
    @Transactional(readOnly = true)
    public PatientResponseDTO getById(Long id) {
        return PatientResponseDTO.from(findEntityById(id));
    }

    // Feature 9 & 10: Pagination + Sorting, with an optional name filter
    @Transactional(readOnly = true)
    public Page<PatientResponseDTO> getAll(String nameFilter, Pageable pageable) {
        Page<Patient> page = (nameFilter != null && !nameFilter.isBlank())
                ? patientRepository.findByNameContainingIgnoreCase(nameFilter, pageable)
                : patientRepository.findAll(pageable);
        return page.map(PatientResponseDTO::from);
    }

    // Feature 11: One-to-One - attach/replace a Patient's Insurance.
    // Feature 13: Cascade ALL means saving/removing the Patient cascades to Insurance.
    // Feature 14: Orphan Removal means replacing the insurance reference here deletes
    // the previously attached Insurance row automatically (it becomes an "orphan").
    public PatientResponseDTO attachInsurance(Long patientId, InsuranceRequestDTO dto) {
        Patient patient = findEntityById(patientId);
        if (insuranceRepository.existsByPolicyNumber(dto.getPolicyNumber())) {
            throw new DuplicateResourceException("Policy number already in use: " + dto.getPolicyNumber());
        }
        Insurance insurance = new Insurance();
        insurance.setProvider(dto.getProvider());
        insurance.setPolicyNumber(dto.getPolicyNumber());
        insurance.setCoverageAmount(dto.getCoverageAmount());
        insurance.setExpiryDate(dto.getExpiryDate());
        patient.setInsurance(insurance); // old Insurance (if any) becomes orphaned and is deleted
        return PatientResponseDTO.from(patient);
    }

    // Feature 4: Update via dirty checking
    public PatientResponseDTO update(Long id, PatientRequestDTO dto) {
        Patient patient = findEntityById(id);
        assertPhoneAvailable(dto.getPhone(), id);
        patient.setName(dto.getName());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        return PatientResponseDTO.from(patient);
    }

    // Feature 5 (soft delete cascades to Insurance + Prescriptions via CascadeType.ALL
    // at the JPA level, though @SQLDelete only rewrites the direct DELETE statement -
    // see README for the caveat on cascading soft deletes)
    public void delete(Long id) {
        Patient patient = findEntityById(id);
        patientRepository.delete(patient);
    }

    private Patient findEntityById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + id));
    }

    // Phone is optional but must be unique when provided; skip the check on a blank value
    // and exclude the patient's own id so re-saving an unchanged value doesn't self-conflict.
    private void assertPhoneAvailable(String phone, Long excludingId) {
        if (!StringUtils.hasText(phone)) {
            return;
        }
        boolean taken = (excludingId == null)
                ? patientRepository.existsByPhone(phone)
                : patientRepository.existsByPhoneAndIdNot(phone, excludingId);
        if (taken) {
            throw new DuplicateResourceException("Phone number already in use: " + phone);
        }
    }
}
