package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.dto.DoctorRequestDTO;
import com.odyssey.hospitalmanagementsystem.dto.DoctorResponseDTO;
import com.odyssey.hospitalmanagementsystem.exception.DuplicateResourceException;
import com.odyssey.hospitalmanagementsystem.model.Department;
import com.odyssey.hospitalmanagementsystem.model.Doctor;
import com.odyssey.hospitalmanagementsystem.repository.DepartmentRepository;
import com.odyssey.hospitalmanagementsystem.repository.DoctorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    // Feature 1 & 2: Entity creation + Persist Data
    // Feature 6: Many-to-One - a Doctor is linked to a Department by id
    public DoctorResponseDTO create(DoctorRequestDTO dto) {
        assertEmailAvailable(dto.getEmail(), null);
        assertPhoneAvailable(dto.getPhone(), null);

        Doctor doctor = new Doctor();
        doctor.setName(dto.getName());
        doctor.setSpecialization(dto.getSpecialization());
        doctor.setEmail(dto.getEmail());
        doctor.setPhone(dto.getPhone());

        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new EntityNotFoundException("Department not found: " + dto.getDepartmentId()));
            doctor.setDepartment(department);
        }
        return DoctorResponseDTO.from(doctorRepository.save(doctor));
    }

    // Feature 3: Find by ID
    @Transactional(readOnly = true)
    public DoctorResponseDTO getById(Long id) {
        return DoctorResponseDTO.from(findEntityById(id));
    }

    // Feature 9 & 10: Pagination + Sorting (multi-field sort supplied via Pageable, e.g.
    // ?sort=specialization,asc&sort=name,desc)
    @Transactional(readOnly = true)
    public Page<DoctorResponseDTO> getAll(Pageable pageable) {
        return doctorRepository.findAll(pageable).map(DoctorResponseDTO::from);
    }

    // Feature 27: Named Query usage
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> findBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(DoctorResponseDTO::from)
                .collect(Collectors.toList());
    }

    // Feature 17: Custom JPQL with multiple conditions
    @Transactional(readOnly = true)
    public Page<DoctorResponseDTO> search(String specialization, Long departmentId, Pageable pageable) {
        return doctorRepository.searchDoctors(specialization, departmentId, pageable).map(DoctorResponseDTO::from);
    }

    // Feature 4: Update via dirty checking
    public DoctorResponseDTO update(Long id, DoctorRequestDTO dto) {
        Doctor doctor = findEntityById(id);
        assertEmailAvailable(dto.getEmail(), id);
        assertPhoneAvailable(dto.getPhone(), id);
        doctor.setName(dto.getName());
        doctor.setSpecialization(dto.getSpecialization());
        doctor.setEmail(dto.getEmail());
        doctor.setPhone(dto.getPhone());
        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new EntityNotFoundException("Department not found: " + dto.getDepartmentId()));
            doctor.setDepartment(department);
        }
        return DoctorResponseDTO.from(doctor); // dirty checking persists changes automatically
    }

    // Feature 23: Optimistic Locking demo. The client must send the `version` it last read.
    // If another transaction updated the row in the meantime, Hibernate throws
    // OptimisticLockException (wrapped by Spring as ObjectOptimisticLockingFailureException)
    // instead of silently overwriting the other change ("lost update").
    public DoctorResponseDTO updateWithVersionCheck(Long id, Long expectedVersion, String newPhone) {
        Doctor doctor = findEntityById(id);
        if (!doctor.getVersion().equals(expectedVersion)) {
            throw new ObjectOptimisticLockingFailureException(Doctor.class, id);
        }
        assertPhoneAvailable(newPhone, id);
        doctor.setPhone(newPhone);
        return DoctorResponseDTO.from(doctor);
    }

    // Feature 5: Delete
    public void delete(Long id) {
        Doctor doctor = findEntityById(id);
        doctorRepository.delete(doctor);
    }

    private Doctor findEntityById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found: " + id));
    }

    // Email/phone are unique per doctor. Blank values are allowed (both fields are optional)
    // and skip the check entirely - only non-blank values are checked for collisions, and the
    // doctor's own current id is excluded so re-saving an unchanged value doesn't self-conflict.
    private void assertEmailAvailable(String email, Long excludingId) {
        if (!StringUtils.hasText(email)) {
            return;
        }
        boolean taken = (excludingId == null)
                ? doctorRepository.existsByEmail(email)
                : doctorRepository.existsByEmailAndIdNot(email, excludingId);
        if (taken) {
            throw new DuplicateResourceException("Email already in use: " + email);
        }
    }

    private void assertPhoneAvailable(String phone, Long excludingId) {
        if (!StringUtils.hasText(phone)) {
            return;
        }
        boolean taken = (excludingId == null)
                ? doctorRepository.existsByPhone(phone)
                : doctorRepository.existsByPhoneAndIdNot(phone, excludingId);
        if (taken) {
            throw new DuplicateResourceException("Phone number already in use: " + phone);
        }
    }
}
