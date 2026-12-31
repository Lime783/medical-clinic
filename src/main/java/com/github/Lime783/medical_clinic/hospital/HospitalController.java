package com.github.Lime783.medical_clinic.hospital;

import com.github.Lime783.medical_clinic.hospital.command.CommandAddHospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Hospitals", description = "Hospitals catalog: browse, add, change and remove hospitals")
@RestController
@RequestMapping("/hospitals")
@AllArgsConstructor
public class HospitalController {
    private HospitalService hospitalService;

    @GetMapping("/{id}")
    public HospitalDto getHospital(@PathVariable UUID id) {
        return hospitalService.findById(id);
    }

    @GetMapping
    public List<HospitalDto> getAllHospitals() {
        return hospitalService.findAll();
    }

    @PostMapping
    public ResponseEntity<HospitalDto> saveHospital(@Valid @RequestBody CommandAddHospital command) {
        HospitalDto saved = hospitalService.add(command);
        return ResponseEntity.created(URI.create("/hospitals/" + saved.id())).body(saved);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHospital(@PathVariable UUID id) {
        hospitalService.deleteById(id);
    }
}
