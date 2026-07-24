package com.odyssey.hospitalmanagementsystem.repository;


import com.odyssey.hospitalmanagementsystem.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Feature 9 & 10: Pagination + Sorting
    Page<Patient> findAll(Pageable pageable);

    Page<Patient> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Uniqueness check: phone must be unique across patients, skipping the patient being edited
    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}

