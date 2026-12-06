package com.github.Lime783.medical_clinic.hospital_doctor;

import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.doctor.mapper.DoctorMapper;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.hospital.Hospital;
import com.github.Lime783.medical_clinic.hospital.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HospitalDoctorService {
    private final HospitalRepository hospitalRepository;
    private final DoctorMapper doctorMapper;

    public List<DoctorDto> findDoctors(UUID hospitalId) {
        return getDoctorsDtoFromHospital(searchForHospital(hospitalId));
    }

    private List<DoctorDto> getDoctorsDtoFromHospital(Hospital hospital) {
        return hospital.getDoctors().stream()
                .map(doctorMapper::toDto)
                .toList();
    }

    private Hospital searchForHospital(UUID hospitalId) {
        return hospitalRepository.findById(hospitalId).orElseThrow(() -> new ClinicException(ClinicError.HOSPITAL_NOT_FOUND,
                "Hospital with id " + hospitalId + "does not exist"));
    }
}
