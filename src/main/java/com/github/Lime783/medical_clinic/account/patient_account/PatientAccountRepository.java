package com.github.Lime783.medical_clinic.account.patient_account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PatientAccountRepository extends JpaRepository<PatientAccount, UUID> {

}
