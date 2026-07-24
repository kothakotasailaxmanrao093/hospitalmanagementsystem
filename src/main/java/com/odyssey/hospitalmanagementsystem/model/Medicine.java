package com.odyssey.hospitalmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "medicines")
@SQLDelete(sql = "UPDATE medicines SET deleted = true WHERE id = ? AND version = ?")
@SQLRestriction("deleted = false")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "com.odyssey.hospitalmanagementsystem.model.Medicine")
public class Medicine extends BaseEntity {

    @NotBlank(message = "Medicine name is required")
    @Column(nullable = false)
    private String name;

    private String manufacturer;

    @PositiveOrZero(message = "Price cannot be negative")
    private Double price;

    @PositiveOrZero(message = "Stock cannot be negative")
    private Integer stockQuantity;

    @JsonIgnore
    @ManyToMany(mappedBy = "medicines", fetch = FetchType.LAZY)
    private Set<Prescription> prescriptions = new HashSet<>();
}