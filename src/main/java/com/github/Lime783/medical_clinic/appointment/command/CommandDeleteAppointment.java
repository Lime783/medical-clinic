package com.github.Lime783.medical_clinic.appointment.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CommandDeleteAppointment(
        @NotNull
        UUID appointmentId
) {
}
