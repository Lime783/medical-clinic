package com.github.Lime783.medical_clinic.hospital_doctor;

import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Hospital doctors", description = "Doctors of one hospital")
@RestController
@RequestMapping("/hospitals/{id}/doctors")
@RequiredArgsConstructor
public class HospitalDoctorController {

    private final HospitalDoctorService hospitalDoctorService;

    @GetMapping
    public List<DoctorDto> findDoctors(@PathVariable UUID id) {
        return hospitalDoctorService.findDoctors(id);
    }
}
