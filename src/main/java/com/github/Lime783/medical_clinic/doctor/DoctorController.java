package com.github.Lime783.medical_clinic.doctor;

import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.command.CommandChangeFallbackDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Doctors", description = "Doctors catalog: browse, add, change and remove doctors")
@RestController
@RequestMapping("/doctors")
@AllArgsConstructor
public class DoctorController {
    private DoctorService doctorService;

    @GetMapping
    public List<DoctorDto> getAllDoctors() {
        return doctorService.findAll();
    }

    @PostMapping
    public ResponseEntity<DoctorDto> saveDoctor(@Valid @RequestBody CommandAddDoctor command) {
        DoctorDto saved = doctorService.add(command);
        return ResponseEntity.created(URI.create("/doctors/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    public DoctorDto changeFallbackDoctor(@PathVariable("id") UUID primaryDoctorId,
                                          @Valid @RequestBody CommandChangeFallbackDoctor command) {
        return doctorService.changeFallbackDoctor(primaryDoctorId, command);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDoctor(@PathVariable UUID id) {
        doctorService.deleteById(id);
    }
}