package com.odyssey.hospitalmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "doctors")
@SQLDelete(sql = "UPDATE doctors SET deleted = true WHERE id = ? AND version = ?")
@SQLRestriction("deleted = false")
@NamedEntityGraph(
        name = "Doctor.withPrescriptions",
        attributeNodes = @NamedAttributeNode("prescriptions")
)
@NamedQuery(
        name = "Doctor.findBySpecialization",
        query = "SELECT d FROM Doctor d WHERE d.specialization = :specialization"
)
public class Doctor extends BaseEntity {

    @NotBlank(message = "Doctor name is required")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    @Email(message = "Email must be valid")
    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @JsonIgnore
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<Prescription> prescriptions = new ArrayList<>();
}
