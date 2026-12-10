package com.github.Lime783.medical_clinic.doctor.mapper;

import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DoctorMapper {

    @Mapping(source = "fallbackDoctor.id", target = "fallbackDoctorId")
    DoctorDto toDto(Doctor doctor);

    List<DoctorDto> toDto(List<Doctor> doctors);

    @Mapping(target = "fallbackDoctor", ignore = true)
    Doctor toEntity(CommandAddDoctor command);
}
