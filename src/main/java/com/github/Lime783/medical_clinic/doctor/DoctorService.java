package com.github.Lime783.medical_clinic.doctor;


import com.github.Lime783.medical_clinic.appointment.AppointmentRepository;
import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.command.CommandChangeFallbackDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.doctor.mapper.DoctorMapper;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import jakarta.transaction.Transactional;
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

    @Transactional
    public void deleteById(UUID id) {
        Doctor doctor = getDoctorFromDatabase(id);
        if (appointmentRepository.existsByDoctorId(doctor.getId())) {
            throw new ClinicException(ClinicError.DOCTOR_HAS_APPOINTMENTS,
                    "Doctor with id " + id + " has pending appointment");
        }
        boolean isSomeonesFallbackDoctor = doctorRepository.existsByFallbackDoctorId(doctor.getId());
        if (isSomeonesFallbackDoctor) {
            throw new ClinicException(ClinicError.DOCTOR_IS_FALLBACK_DOCTOR,
                    "Doctor with id " + id + "is someones fallback");
        }
        doctorRepository.deleteById(id);
    }

    @Transactional
    public DoctorDto changeFallbackDoctor(UUID primaryDoctorId, CommandChangeFallbackDoctor command) {
        Doctor primaryDoctor = getDoctorFromDatabase(primaryDoctorId);
        Doctor fallbackDoctor = getDoctorFromDatabase(command.fallbackDoctorId());
        if (primaryDoctor.getId().equals(fallbackDoctor.getId())) {
            throw new ClinicException(ClinicError.DOCTOR_SELF_ASSIGNED,
                    "A doctor cannot be assigned as their own fallback");
        }
        if (doctorRepository.existsByFallbackDoctorId(command.fallbackDoctorId())) {
            throw new ClinicException(ClinicError.DOCTOR_ALREADY_ASSIGNED,
                    "Doctor with id " + command.fallbackDoctorId() + " has already been assigned as a fallback doctor");
        }
        primaryDoctor.changeFallbackDoctor(fallbackDoctor);
        return doctorMapper.toDto(doctorRepository.save(primaryDoctor));
    }

    private Doctor getDoctorFromDatabase(UUID id) {
        return doctorRepository.findById(id).orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND,
                "Doctor with id " + id + " not found"));
    }
}