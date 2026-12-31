package com.github.Lime783.medical_clinic.account.patient_account;

import com.github.Lime783.medical_clinic.account.Role;
import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.patient_account.mapper.PatientAccountMapper;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientAccountTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PatientAccountRepository patientAccountRepository;
    @Mock
    private PatientAccountMapper patientAccountMapper;
    @InjectMocks
    private PatientAccountService patientAccountService;

    private Patient goodPatient;
    private PatientAccount goodAccount;

    @BeforeEach
    void setUp() {
        goodPatient = new Patient("123456789", "Ryszard", "Pejardowski", "111222333", LocalDate.of(1971, 2, 3));
        ReflectionTestUtils.setField(goodPatient, "id", UUID.fromString("12345678-e29b-41d4-a716-446655440000"));
        goodAccount = new PatientAccount(goodPatient);
        ReflectionTestUtils.setField(goodAccount, "id", UUID.fromString("00001111-e29b-41d4-a716-446655440000"));
    }

    @Nested
    class GoodTests{

        @Test
        void findById_patientExists_returnsDto(){
            // given
            AccountDto goodAccountDto = toDto(goodAccount);
            when(patientAccountMapper.toDto(goodAccount)).thenReturn(toDto(goodAccount));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodAccount));

            // when
            AccountDto foundAccount = patientAccountService.findPatientById(goodPatient.getId());

            // then
            assertEquals(goodAccountDto, foundAccount);
        }

        @Test
        void addAccount_newAccount_returnsDto(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            AccountDto goodAccountDto = toDto(goodAccount);
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.empty());
            when(patientAccountRepository.save(any(PatientAccount.class))).thenReturn(goodAccount);
            when(patientAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = patientAccountService.save(goodPatient.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changeAccountDetails_existingAccount_returnsDto(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            AccountDto goodAccountDto = toDto(goodAccount);
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodAccount));
            when(patientAccountRepository.save(any(PatientAccount.class))).thenReturn(goodAccount);
            when(patientAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = patientAccountService.save(goodPatient.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changeEmail_accountExists_returnsDto(){
            // given
            CommandChangeEmail command = new CommandChangeEmail("abc@wp.pl");
            AccountDto goodAccountDto = toDto(goodAccount);
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodAccount));
            when(patientAccountRepository.save(any(PatientAccount.class))).thenReturn(goodAccount);
            when(patientAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = patientAccountService.changeEmail(goodPatient.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changePassword_accountExists_returnsDto(){
            // given
            CommandChangePassword command = new CommandChangePassword("87654321");
            AccountDto goodAccountDto = toDto(goodAccount);
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodAccount));
            when(patientAccountRepository.save(any(PatientAccount.class))).thenReturn(goodAccount);
            when(patientAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = patientAccountService.changePassword(goodPatient.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }
    }

    @Nested
    class BadTests{

        @Test
        void findById_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodAccount));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientAccountService.findPatientById(goodPatient.getId()));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }

        @Test
        void addAccount_patientDoesNotExist_throwsPatientNotFoundException(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientAccountService.save(goodPatient.getId(), command));
            assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
            verify(patientAccountRepository, never()).save(any(PatientAccount.class));
        }

        @Test
        void changeEmail_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            CommandChangeEmail command = new CommandChangeEmail("abc@wp.pl");
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientAccountService.changeEmail(goodPatient.getId(), command));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }

        @Test
        void changePassword_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            CommandChangePassword command = new CommandChangePassword("87654321");
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(patientAccountRepository.findById(goodPatient.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientAccountService.changePassword(goodPatient.getId(), command));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }
    }

    private AccountDto toDto(PatientAccount account){
        return new AccountDto(account.getId(), Role.DOCTOR);
    }
}