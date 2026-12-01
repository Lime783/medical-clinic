package com.github.Lime783.medical_clinic.hospital.mapper;

import com.github.Lime783.medical_clinic.hospital.Hospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HospitalMapper {
    HospitalDto toDto(Hospital hospital);
}
