package com.github.Lime783.medical_clinic.doctor.mapper;

import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DoctorMapper {
    DoctorDto toDto(Doctor doctor);
}
