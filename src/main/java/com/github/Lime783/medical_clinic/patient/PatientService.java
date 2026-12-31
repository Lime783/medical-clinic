package com.github.Lime783.medical_clinic.patient;

import com.github.Lime783.medical_clinic.appointment.AppointmentRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.command.CommandAddPatient;
import com.github.Lime783.medical_clinic.patient.command.CommandUpdatePatient;
import com.github.Lime783.medical_clinic.patient.dto.PatientDto;
import com.github.Lime783.medical_clinic.patient.mapper.PatientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    private final AppointmentRepository appointmentRepository;

    @Transactional
    public PatientDto add(CommandAddPatient command) {
        Patient patientToAdd = patientMapper.toEntity(command);
        if (patientRepository.findByPhoneNumber(command.phoneNumber()).isPresent()) {
            throw new ClinicException(ClinicError.PATIENT_ALREADY_EXISTS, "This patient already exists");
        }
        return patientMapper.toDto(patientRepository.save(patientToAdd));
    }

    @Transactional
    public void deleteByPhoneNumber(String phoneNumber) {
        if (appointmentRepository.existsByPatientId(getPatientModel(phoneNumber).getId())) {
            throw new ClinicException(ClinicError.PATIENT_HAS_APPOINTMENTS,
                    "Patient with id: " + getPatientModel(phoneNumber).getId() + " has pending appointments");
        }
        patientRepository.deleteByPhoneNumber(phoneNumber);
    }

    @Transactional(readOnly = true)
    public PatientDto findByPhoneNumber(String phoneNumber) {
        return patientRepository.findByPhoneNumber(phoneNumber)
                .map(patientMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.PATIENT_NOT_FOUND,
                        "Patient not found"));
    }

    @Transactional(readOnly = true)
    public List<PatientDto> findAll() {
        return patientMapper.toDto(patientRepository.findAll());
    }

    @Transactional
    public PatientDto update(String phoneNumber, CommandUpdatePatient command) {
        Patient existing = getPatientModel(phoneNumber);
        existing.changeIdCardNo(command.idCardNo());
        existing.changeFirstName(command.firstName());
        existing.changeLastName(command.lastName());
        existing.changePhoneNumber(command.phoneNumber());
        existing.changeBirthday(command.birthday());
        return patientMapper.toDto(existing);
    }

    private Patient getPatientModel(String phoneNumber) {
        return patientRepository.findByPhoneNumber(phoneNumber).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient not found"));
    }
}
