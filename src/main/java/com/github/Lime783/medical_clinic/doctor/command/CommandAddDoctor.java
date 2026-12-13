package com.github.Lime783.medical_clinic.doctor.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.Length;

import java.util.UUID;

public record CommandAddDoctor(

        @NotBlank(message = "name cannot be blank")
        @Length(min = 2, message = "name must be at least 2 characters long")
        String name,

        @NotBlank(message = "surname cannot be blank")
        @Length(min = 2, message = "surname name must be at least 2 characters long")
        String surname,

        @NotBlank(message = "specialization cannot be blank")
        @Pattern(
                regexp = "^(?!.*zbijanie\\s+bąków).*$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "You cannot zbijać bąki at work"
        )
        String specialization,

        UUID fallbackDoctorId) {
}
