package com.github.Lime783.medical_clinic.account;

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
@RequestMapping("/patients/{id}/account")
@AllArgsConstructor
public class AccountController {
    private AccountService accountService;

    @GetMapping
    public AccountDto getAccount(@PathVariable UUID id) {
        return accountService.findById(id);
    }


    @PutMapping
    public AccountDto saveAccount(@PathVariable UUID id,
                                  @Valid @RequestBody CommandAddAccount command) {
        return accountService.save(id, command);
    }

    @PatchMapping("new-email")
    public AccountDto changeEmail(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangeEmail command) {
        return accountService.changeEmail(id, command);
    }

    @PatchMapping("/new-password")
    public AccountDto changePassword(@PathVariable UUID id,
                                     @Valid @RequestBody CommandChangePassword command) {
        return accountService.changePassword(id, command);
    }


//
//    // PUT, bo request niesie całe szczegóły: pierwszy zakłada, każdy następny zastępuje
//    @Operation(summary = "Create or replace the details of one book")
//    @ApiResponse(responseCode = "200", description = "Details saved")
//    @ApiResponse(responseCode = "400", description = "Invalid fields or body is not JSON",
//            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    @ApiResponse(responseCode = "404", description = "No book with this id",
//            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
//    @PutMapping
//    public BookDetailsDto save(@PathVariable Long id,
//                               @Valid @RequestBody BookDetailsCommand command) {
//        return bookDetailsService.save(id, command);
//    }
//    }

}
