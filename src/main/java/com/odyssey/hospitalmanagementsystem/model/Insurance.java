package com.odyssey.hospitalmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;


@Getter
@Setter
@Entity
@Table(name = "insurances")
@SQLDelete(sql = "UPDATE insurances SET deleted = true WHERE id = ? AND version = ?")
@SQLRestriction("deleted = false")
public class Insurance extends BaseEntity {

    @NotBlank(message = "Provider name is required")
    private String provider;

    @NotBlank(message = "Policy number is required")
    @Column(unique = true)
    private String policyNumber;

    @Positive(message = "Coverage amount must be positive")
    private Double coverageAmount;

    private LocalDate expiryDate;

    @JsonIgnore
    @OneToOne(mappedBy = "insurance", fetch = FetchType.LAZY)
    private Patient patient;
}
