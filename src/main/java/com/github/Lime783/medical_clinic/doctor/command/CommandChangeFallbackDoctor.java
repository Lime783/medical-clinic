package com.github.Lime783.medical_clinic.doctor.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CommandChangeFallbackDoctor(
        @NotNull
        UUID fallbackDoctorId
) {
}
