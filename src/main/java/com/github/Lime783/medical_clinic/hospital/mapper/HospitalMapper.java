package com.github.Lime783.medical_clinic.hospital.mapper;

import com.github.Lime783.medical_clinic.hospital.Hospital;
import com.github.Lime783.medical_clinic.hospital.command.CommandAddHospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HospitalMapper {
    HospitalDto toDto(Hospital hospital);

    List<HospitalDto> toDto(List<Hospital> hospitals);

    Hospital toEntity(CommandAddHospital command);
}
