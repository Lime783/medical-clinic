package com.github.Lime783.medical_clinic.doctor;

import com.github.Lime783.medical_clinic.hospital.Hospital;
import com.github.Lime783.medical_clinic.patient.Patient;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    private String specialization;

    @ManyToMany(mappedBy = "doctors")
    private Set<Hospital> hospitals = new HashSet<>();
}
