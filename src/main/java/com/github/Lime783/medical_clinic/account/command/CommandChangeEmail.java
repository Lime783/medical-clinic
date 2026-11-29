package com.github.Lime783.medical_clinic.account.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CommandChangeEmail(
        @JsonProperty("new-email")
        @NotBlank(message = "Email cannot be blank or null")
        @Email(message = "Email must resemble an email")
        String newEmail
) {
}
