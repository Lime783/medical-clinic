package com.github.Lime783.medical_clinic.appointment.command;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommandAddAppointment(
        @NotNull
        UUID patientId,

        @NotNull
        UUID doctorId,

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime
) {
}
