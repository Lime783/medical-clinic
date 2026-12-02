package com.github.Lime783.medical_clinic.account.doctor_account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DoctorAccountRepository extends JpaRepository<DoctorAccount, UUID> {

}
