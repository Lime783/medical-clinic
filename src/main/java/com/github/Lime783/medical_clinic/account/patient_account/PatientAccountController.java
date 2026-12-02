package com.github.Lime783.medical_clinic.account.patient_account;

import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Accounts", description = "Accounts catalog: browse, add and modify accounts")
@RestController
@RequestMapping("/accounts/patient/{id}")
@AllArgsConstructor
public class PatientAccountController {

    private PatientAccountService patientAccountService;

    @GetMapping
    public AccountDto getPatientAccount(@PathVariable UUID id) {
        return patientAccountService.findPatientById(id);
    }

    @PutMapping
    public AccountDto saveAccount(@PathVariable UUID id,
                                  @Valid @RequestBody CommandAddAccount command) {
        return patientAccountService.save(id, command);
    }

    @PatchMapping("/new-email")
    public AccountDto changeEmail(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangeEmail command) {
        return patientAccountService.changeEmail(id, command);
    }

    @PatchMapping("/new-password")
    public AccountDto changePassword(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangePassword command) {
        return patientAccountService.changePassword(id, command);
    }
}
