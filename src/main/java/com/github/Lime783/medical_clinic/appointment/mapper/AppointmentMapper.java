package com.github.Lime783.medical_clinic.appointment.mapper;

import com.github.Lime783.medical_clinic.appointment.Appointment;
import com.github.Lime783.medical_clinic.appointment.dto.AppointmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppointmentMapper {

    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "doctorId", source = "doctor.id")
    AppointmentDto toDto(Appointment appointment);

    List<AppointmentDto> toDto(List<Appointment> appointments);
}
