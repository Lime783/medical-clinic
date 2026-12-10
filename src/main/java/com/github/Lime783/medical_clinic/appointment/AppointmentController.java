package com.github.Lime783.medical_clinic.appointment;

import com.github.Lime783.medical_clinic.appointment.command.CommandAddAppointment;
import com.github.Lime783.medical_clinic.appointment.command.CommandDeleteAppointment;
import com.github.Lime783.medical_clinic.appointment.dto.AppointmentDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Appointments", description = "Appointments catalog: browse, add, change and remove appointments")
@RestController
@RequestMapping("/appointments")
@AllArgsConstructor
public class AppointmentController {

    private AppointmentService appointmentService;

    @GetMapping("/{id}")
    public AppointmentDto findById(@PathVariable UUID id) {
        return appointmentService.findById(id);
    }

    @GetMapping("/patient/{id}")
    public List<AppointmentDto> findByPatientId(@PathVariable(name = "id") UUID patientId) {
        return appointmentService.findAllByPatientId(patientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDto create(@Valid @RequestBody CommandAddAppointment command) {
        return appointmentService.addTest(command); // TODO: ZMIENIC POOTEM
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable CommandDeleteAppointment command) {
        appointmentService.deleteById(command.appointmentId());
    }
}
