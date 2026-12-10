package com.github.Lime783.medical_clinic.account.patient_account;

import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.account.patient_account.mapper.PatientAccountMapper;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientAccountService {

    private final PatientRepository patientRepository;
    private final PatientAccountRepository patientAccountRepository;
    private final PatientAccountMapper patientAccountMapper;

    @Transactional(readOnly = true)
    public AccountDto findPatientById(UUID patientId) {
        return patientAccountRepository.findById(patientId)
                .map(patientAccountMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + patientId + " not found"));
    }

    @Transactional
    public AccountDto save(UUID patientId, CommandAddAccount command) {
        Patient patient = patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        PatientAccount patientAccount = patientAccountRepository.findById(patientId).orElseGet(() -> new PatientAccount(patient));
        patientAccount.changeEmail(command.email());
        patientAccount.changePassword(command.password());
        patientAccount.setRole(command.role());
        return patientAccountMapper.toDto(patientAccountRepository.save(patientAccount));
    }

    @Transactional
    public AccountDto changeEmail(UUID patientId, CommandChangeEmail command) {
        patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        PatientAccount patientAccount = patientAccountRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Patient with id " + patientId + " does not have an account"));
        patientAccount.changeEmail(command.newEmail());
        return patientAccountMapper.toDto(patientAccountRepository.save(patientAccount));
    }

    @Transactional
    public AccountDto changePassword(UUID patientId, CommandChangePassword command) {
        patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        PatientAccount patientAccount = patientAccountRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Patient with id " + patientId + " does not have an account"));
        patientAccount.changePassword(command.newPassword());
        return patientAccountMapper.toDto(patientAccountRepository.save(patientAccount));
    }
}
