package com.github.Lime783.medical_clinic.patient;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    void deleteByPhoneNumber(String email);

    Optional<Patient> findByPhoneNumber(String phoneNumber);
}
