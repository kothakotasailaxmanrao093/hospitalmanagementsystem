package com.odyssey.hospitalmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@Entity
@Table(name = "departments")
@SQLDelete(sql = "UPDATE departments SET deleted = true WHERE id = ? AND version = ?")
@SQLRestriction("deleted = false")
public class Department extends BaseEntity {

    @NotBlank(message = "Department name is required") // feature 20: Validation
    @Column(nullable = false, unique = true)
    private String name;

    private String location;

    @JsonIgnore
    @OneToMany(mappedBy = "department", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<Doctor> doctors = new ArrayList<>();
}