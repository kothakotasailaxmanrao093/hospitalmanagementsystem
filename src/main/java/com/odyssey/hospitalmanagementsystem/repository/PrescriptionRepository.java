package com.odyssey.hospitalmanagementsystem.repository;

import com.odyssey.hospitalmanagementsystem.dto.DoctorPrescriptionReportDTO;
import com.odyssey.hospitalmanagementsystem.dto.PrescriptionSummaryDTO;
import com.odyssey.hospitalmanagementsystem.model.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;


public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    // Feature 8: Basic JPQL joining related entities (Doctor, Patient)
    @Query("SELECT p FROM Prescription p WHERE p.doctor.id = :doctorId")
    List<Prescription> findByDoctorId(@Param("doctorId") Long doctorId);

    // Feature 17: Custom JPQL with multiple conditions
    @Query("SELECT p FROM Prescription p WHERE p.patient.id = :patientId " +
            "AND p.prescriptionDate BETWEEN :startDate AND :endDate")
    List<Prescription> findByPatientAndDateRange(@Param("patientId") Long patientId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);

    // Feature 18: DTO Projection via JPQL constructor expression
    @Query("SELECT new com.odyssey.hospitalmanagementsystem.dto.PrescriptionSummaryDTO(" +
            "p.id, d.name, pat.name, p.diagnosis, p.prescriptionDate) " +
            "FROM Prescription p JOIN p.doctor d JOIN p.patient pat")
    Page<PrescriptionSummaryDTO> findSummaries(Pageable pageable);

    // Feature 22: Fetch Join fix for N+1 when loading a prescription with its medicines
    @Query("SELECT DISTINCT p FROM Prescription p LEFT JOIN FETCH p.medicines WHERE p.id = :id")
    Prescription findByIdWithMedicines(@Param("id") Long id);

    // Feature 30: Reporting - complex grouped report (joins + grouping via GROUP BY)
    @Query("SELECT new com.odyssey.hospitalmanagementsystem.dto.DoctorPrescriptionReportDTO(" +
            "d.id, d.name, d.specialization, dept.name, COUNT(p.id)) " +
            "FROM Doctor d LEFT JOIN d.department dept LEFT JOIN Prescription p ON p.doctor = d " +
            "GROUP BY d.id, d.name, d.specialization, dept.name")
    Page<DoctorPrescriptionReportDTO> generateDoctorPrescriptionReport(Pageable pageable);
}
