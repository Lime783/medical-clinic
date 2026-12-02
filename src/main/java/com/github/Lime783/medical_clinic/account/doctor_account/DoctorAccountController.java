package com.github.Lime783.medical_clinic.account.doctor_account;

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
@RequestMapping("/accounts/doctor/{id}")
@AllArgsConstructor
public class DoctorAccountController {

    private DoctorAccountService doctorAccountService;

    @GetMapping
    public AccountDto getDoctorAccount(@PathVariable UUID id) {
        return doctorAccountService.findDoctorById(id);
    }

    @PutMapping
    public AccountDto saveAccount(@PathVariable UUID id,
                                  @Valid @RequestBody CommandAddAccount command) {
        return doctorAccountService.save(id, command);
    }

    @PatchMapping("/new-email")
    public AccountDto changeEmail(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangeEmail command) {
        return doctorAccountService.changeEmail(id, command);
    }

    @PatchMapping("/new-password")
    public AccountDto changePassword(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangePassword command) {
        return doctorAccountService.changePassword(id, command);
    }
}
