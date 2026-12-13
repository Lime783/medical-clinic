package com.github.Lime783.medical_clinic.hospital;

import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.hospital.command.CommandAddHospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import com.github.Lime783.medical_clinic.hospital.mapper.HospitalMapper;
import com.github.Lime783.medical_clinic.hospital_doctor.HospitalDoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final HospitalMapper hospitalMapper;

    private final HospitalDoctorService hospitalDoctorService;

    @Transactional(readOnly = true)
    public HospitalDto findById(UUID id) {
        return hospitalRepository.findById(id)
                .map(hospitalMapper::toDto)
                .orElseThrow(() -> new ClinicException(
                        ClinicError.HOSPITAL_NOT_FOUND, "Hospital with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<HospitalDto> findAll() {
        return hospitalMapper.toDto(hospitalRepository.findAll());
    }

    @Transactional
    public HospitalDto add(CommandAddHospital command) {
        Hospital hospitaltoAdd = hospitalMapper.toEntity(command);
        return hospitalMapper.toDto(hospitalRepository.save(hospitaltoAdd));
    }

    public void deleteById(UUID id) {
        if (!(hospitalDoctorService.findDoctors(id).isEmpty())) {
            throw new ClinicException(ClinicError.HOSPITAL_HAS_DOCTORS,
                    "Hospital with id " + id + " has working doctors");
        }
        hospitalRepository.deleteById(id);
    }
}
