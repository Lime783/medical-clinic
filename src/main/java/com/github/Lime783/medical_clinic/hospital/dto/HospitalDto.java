package com.github.Lime783.medical_clinic.hospital.dto;

import java.util.UUID;

public record HospitalDto(UUID id,
                          String name,
                          String city,
                          String zipCode,
                          String street,
                          String buildingNumber) {
}
