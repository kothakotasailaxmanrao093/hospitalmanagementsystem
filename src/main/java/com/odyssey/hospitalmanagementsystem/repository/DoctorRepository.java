package com.odyssey.hospitalmanagementsystem.repository;

import com.odyssey.hospitalmanagementsystem.model.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // Feature 9 & 10: Pagination + Sorting are "free" - just accept Pageable (which carries Sort)
    Page<Doctor> findAll(Pageable pageable);

    // Feature 27: Named Query - defined via @NamedQuery on the Doctor entity, invoked by name here
    List<Doctor> findBySpecialization(String specialization);

    // Feature 21: N+1 Problem reproduction - plain findAll() + lazy access to .getPrescriptions()
    // in a loop (see DemoService) will trigger 1 query for doctors + N queries for prescriptions.

    // Feature 22: Fetch Join fix for the N+1 problem above
    @Query("SELECT DISTINCT d FROM Doctor d LEFT JOIN FETCH d.prescriptions WHERE d.department.id = :deptId")
    List<Doctor> findByDepartmentWithPrescriptionsFetchJoin(@Param("deptId") Long deptId);

    // Feature 28: Entity Graph - alternative, more declarative fix to the N+1 problem
    @EntityGraph(value = "Doctor.withPrescriptions", type = EntityGraph.EntityGraphType.LOAD)
    List<Doctor> findAll();

    // Feature 17: Custom JPQL with multiple conditions
    @Query("SELECT d FROM Doctor d WHERE (:specialization IS NULL OR d.specialization = :specialization) " +
            "AND (:departmentId IS NULL OR d.department.id = :departmentId)")
    Page<Doctor> searchDoctors(@Param("specialization") String specialization,
                               @Param("departmentId") Long departmentId,
                               Pageable pageable);

    // Uniqueness checks: email/phone must be unique across doctors, but skip the
    // doctor being edited so it doesn't conflict with its own current value.
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
