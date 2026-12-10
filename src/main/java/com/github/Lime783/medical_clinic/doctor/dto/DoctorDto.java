package com.github.Lime783.medical_clinic.doctor.dto;

import java.util.UUID;

public record DoctorDto(UUID id,
                        String name,
                        String surname,
                        String specialization,
                        UUID fallbackDoctorId) {
}
