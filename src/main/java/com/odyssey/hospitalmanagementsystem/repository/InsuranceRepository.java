package com.odyssey.hospitalmanagementsystem.repository;

import com.odyssey.hospitalmanagementsystem.model.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
    boolean existsByPolicyNumber(String policyNumber);
}