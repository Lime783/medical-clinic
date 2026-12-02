package com.github.Lime783.medical_clinic.doctor.command;

import jakarta.validation.constraints.NotBlank;

public record CommandAddDoctor(

        @NotBlank(message = "name cannot be blank")
        String name,

        @NotBlank(message = "surname cannot be blank")
        String surname,

        @NotBlank(message = "specialization cannot be blank")
        String specialization) {
}
