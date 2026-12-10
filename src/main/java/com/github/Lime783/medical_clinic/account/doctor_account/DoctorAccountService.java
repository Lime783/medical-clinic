package com.github.Lime783.medical_clinic.account.doctor_account;

import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.doctor_account.mapper.DoctorAccountMapper;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.DoctorRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorAccountService {

    private final DoctorRepository doctorRepository;
    private final DoctorAccountRepository doctorAccountRepository;
    private final DoctorAccountMapper doctorAccountMapper;

    @Transactional(readOnly = true)
    public AccountDto findDoctorById(UUID doctorId) {
        return doctorAccountRepository.findById(doctorId)
                .map(doctorAccountMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + doctorId + " not found"));
    }

    @Transactional
    public AccountDto save(UUID doctorId, CommandAddAccount command) {
        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new ClinicException(
                ClinicError.DOCTOR_NOT_FOUND, "Doctor with id " + doctorId + " not found"));
        DoctorAccount doctorAccount = doctorAccountRepository.findById(doctorId).orElseGet(() -> new DoctorAccount(doctor));
        doctorAccount.changeEmail(command.email());
        doctorAccount.changePassword(command.password());
        doctorAccount.setRole(command.role());
        return doctorAccountMapper.toDto(doctorAccountRepository.save(doctorAccount));
    }

    @Transactional
    public AccountDto changeEmail(UUID doctorId, CommandChangeEmail command) {
        doctorRepository.findById(doctorId).orElseThrow(() -> new ClinicException(
                ClinicError.DOCTOR_NOT_FOUND, "Doctor with id " + doctorId + " not found"));
        DoctorAccount doctorAccount = doctorAccountRepository.findById(doctorId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Doctor with id " + doctorId + " does not have an account"));
        doctorAccount.changeEmail(command.newEmail());
        return doctorAccountMapper.toDto(doctorAccountRepository.save(doctorAccount));
    }

    @Transactional
    public AccountDto changePassword(UUID doctorId, CommandChangePassword command) {
        doctorRepository.findById(doctorId).orElseThrow(() -> new ClinicException(
                ClinicError.DOCTOR_NOT_FOUND, "Doctor with id " + doctorId + " not found"));
        DoctorAccount doctorAccount = doctorAccountRepository.findById(doctorId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Doctor with id " + doctorId + " does not have an account"));
        doctorAccount.changePassword(command.newPassword());
        return doctorAccountMapper.toDto(doctorAccountRepository.save(doctorAccount));
    }
}
