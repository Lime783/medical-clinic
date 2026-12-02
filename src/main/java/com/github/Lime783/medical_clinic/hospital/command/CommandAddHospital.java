package com.github.Lime783.medical_clinic.hospital.command;

import jakarta.validation.constraints.NotBlank;

public record CommandAddHospital(

        @NotBlank(message = " cannot be blank")
        String name,

        @NotBlank(message = " cannot be blank")
        String city,

        @NotBlank(message = " cannot be blank")
        String zipCode,

        @NotBlank(message = " cannot be blank")
        String street,

        @NotBlank(message = " cannot be blank")
        String buildingNumber
) {
}
