package com.github.Lime783.medical_clinic.doctor;


import com.github.Lime783.medical_clinic.appointment.AppointmentRepository;
import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.doctor.mapper.DoctorMapper;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    private final AppointmentRepository appointmentRepository;

    public List<DoctorDto> findAll() {
        return doctorMapper.toDto(doctorRepository.findAll());
    }

    public DoctorDto add(CommandAddDoctor command) {
        Doctor doctorToAdd = doctorMapper.toEntity(command);
        return doctorMapper.toDto(doctorRepository.save(doctorToAdd));
    }

    public void deleteById(UUID id) {
        if (appointmentRepository.existsByDoctorId(getDoctorFromDatabse(id).getId())) {
            throw new ClinicException(ClinicError.DOCTOR_HAS_APPOINTMENTS,
                    "Doctor with id " + id + " has pending appointment");
        }
        doctorRepository.deleteById(id);
    }

    private Doctor getDoctorFromDatabse(UUID id) {
        return doctorRepository.findById(id).orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND,
                "Doctor with id " + id + " not found"));
    }
}