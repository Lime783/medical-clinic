package com.github.Lime783.medical_clinic.account.dto;

import com.github.Lime783.medical_clinic.account.Role;

import java.util.UUID;

public record AccountDto(
        UUID id,
        Role role
) {
}
