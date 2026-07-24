package com.odyssey.hospitalmanagementsystem.repository;

import com.odyssey.hospitalmanagementsystem.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    // Feature 8: Basic JPQL
    @Query("SELECT m FROM Medicine m WHERE m.stockQuantity < :threshold")
    List<Medicine> findLowStock(int threshold);
}
