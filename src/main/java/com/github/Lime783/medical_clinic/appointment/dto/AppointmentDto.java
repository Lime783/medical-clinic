package com.github.Lime783.medical_clinic.appointment.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentDto(UUID id,
                             UUID patientId,
                             UUID doctorId,
                             LocalDateTime startTime,
                             LocalDateTime endTime) {
}
