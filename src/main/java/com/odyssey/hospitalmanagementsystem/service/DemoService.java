package com.odyssey.hospitalmanagementsystem.service;

import com.odyssey.hospitalmanagementsystem.model.Doctor;
import com.odyssey.hospitalmanagementsystem.model.Medicine;
import com.odyssey.hospitalmanagementsystem.repository.DepartmentRepository;
import com.odyssey.hospitalmanagementsystem.repository.DoctorRepository;
import com.odyssey.hospitalmanagementsystem.repository.MedicineRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemoService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final MedicineRepository medicineRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // ---------------------------------------------------------------
    // Feature 21: N+1 Problem
    // ---------------------------------------------------------------
    // Calling doctorRepository.findAll() with a Doctor.doctors mapping that is LAZY
    // executes ONE query (SELECT * FROM doctors). But then, for EACH doctor, calling
    // doctor.getPrescriptions().size() triggers a SEPARATE lazy-load query
    // (SELECT * FROM prescriptions WHERE doctor_id = ?).
    // Watch the console: for N doctors you'll see 1 + N SELECT statements.
    @Transactional(readOnly = true)
    public String reproduceNPlusOne() {
        List<Doctor> doctors = doctorRepository.findAll(); // 1 query
        StringBuilder sb = new StringBuilder();
        for (Doctor d : doctors) {
            int count = d.getPrescriptions().size(); // +1 query PER doctor (lazy load)
            sb.append(d.getName()).append(" -> ").append(count).append(" prescriptions; ");
        }
        log.warn("N+1 DEMO: executed 1 (doctors) + {} (one per doctor) queries", doctors.size());
        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Feature 22: Fetch Join fix
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public String fixWithFetchJoin(Long departmentId) {
        List<Doctor> doctors = doctorRepository.findByDepartmentWithPrescriptionsFetchJoin(departmentId);
        StringBuilder sb = new StringBuilder();
        for (Doctor d : doctors) {
            sb.append(d.getName()).append(" -> ").append(d.getPrescriptions().size()).append(" prescriptions; ");
        }
        log.info("FETCH JOIN DEMO: executed exactly 1 SQL query for {} doctors", doctors.size());
        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Feature 15: Lazy Loading demonstration (watch the SQL logs)
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public String demonstrateLazyLoading(Long doctorId) {
        log.info("LAZY DEMO: about to fetch Doctor - only the doctors table will be hit");
        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow();
        log.info("LAZY DEMO: doctor fetched, department and prescriptions are still PROXIES (not loaded yet)");

        // Touching the lazy association triggers a second SELECT, only now:
        String deptName = doctor.getDepartment() != null ? doctor.getDepartment().getName() : "N/A";
        log.info("LAZY DEMO: accessed department -> triggered a SECOND SELECT just now. Department = {}", deptName);
        return "Doctor: " + doctor.getName() + ", Department (lazily loaded): " + deptName;
    }

    // ---------------------------------------------------------------
    // Feature 16: Eager vs Lazy comparison
    // ---------------------------------------------------------------
    // Doctor.department is FetchType.LAZY (see Doctor entity) — 2 queries total when accessed.
    // This method shows the EAGER equivalent using a JOIN FETCH in one query, for comparison.
    @Transactional(readOnly = true)
    public String compareEagerVsLazy(Long doctorId) {
        log.info("EAGER DEMO: using JOIN FETCH — department is loaded in the SAME query as the doctor");
        Doctor doctor = entityManager.createQuery(
                        "SELECT d FROM Doctor d LEFT JOIN FETCH d.department WHERE d.id = :id", Doctor.class)
                .setParameter("id", doctorId)
                .getSingleResult();
        String deptName = doctor.getDepartment() != null ? doctor.getDepartment().getName() : "N/A";
        log.info("EAGER DEMO: department already available, NO second query needed. Department = {}", deptName);
        return "Eager fetch result -> Doctor: " + doctor.getName() + ", Department: " + deptName;
    }

    // ---------------------------------------------------------------
    // Feature 26: Batch Processing at least 10,000 records
    // ---------------------------------------------------------------
    // Uses hibernate.jdbc.batch_size=50 (see application.properties) plus periodic
    // flush()+clear() so the persistence context never holds more than one batch's
    // worth of entities in memory - this keeps heap usage flat even for huge inserts.
    @Transactional
    public String batchInsertMedicines(int totalRecords) {
        long start = System.currentTimeMillis();
        int batchSize = 50;
        for (int i = 1; i <= totalRecords; i++) {
            Medicine medicine = new Medicine();
            medicine.setName("Medicine-" + i);
            medicine.setManufacturer("Generic Pharma");
            medicine.setPrice(9.99 + (i % 50));
            medicine.setStockQuantity(100 + (i % 20));
            entityManager.persist(medicine);

            if (i % batchSize == 0) {
                entityManager.flush(); // send the batch to the DB
                entityManager.clear(); // free persistence-context memory
            }
        }
        entityManager.flush();
        entityManager.clear();
        long durationMs = System.currentTimeMillis() - start;
        log.info("BATCH DEMO: inserted {} records in {} ms", totalRecords, durationMs);
        return "Inserted " + totalRecords + " medicines in " + durationMs + " ms";
    }
}
