package com.github.Lime783.medical_clinic.doctor;

import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.hospital.Hospital;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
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

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fallback_doctor_id")
    private Doctor fallbackDoctor;

    @ManyToMany(mappedBy = "doctors")
    private Set<Hospital> hospitals = new HashSet<>();

    @Builder
    public Doctor(String name, String surname, String specialization, Doctor fallbackDoctor) {
        this.name = name;
        this.surname = surname;
        this.specialization = specialization;
        this.fallbackDoctor = fallbackDoctor;
    }

    public void changeFallbackDoctor(Doctor fallbackDoctor) {
        Doctor current = fallbackDoctor;
        while (current != null) {
            if (this.id.equals(current.getId())) {
                throw new ClinicException(ClinicError.CIRCULAR_FALLBACKS,
                        "Assigning doctor " + fallbackDoctor.getId() + " as a fallback would result in a circular dependency");
            }
            current = current.getFallbackDoctor();
        }
        this.fallbackDoctor = fallbackDoctor;
    }
}
