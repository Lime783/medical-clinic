package com.github.Lime783.medical_clinic.account.doctor_account;

import com.github.Lime783.medical_clinic.account.Role;
import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.doctor_account.mapper.DoctorAccountMapper;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.DoctorRepository;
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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorAccountTest {

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DoctorAccountRepository doctorAccountRepository;
    @Mock
    private DoctorAccountMapper doctorAccountMapper;
    @InjectMocks
    private DoctorAccountService doctorAccountService;

    private Doctor goodDoctor;
    private DoctorAccount goodAccount;

    @BeforeEach
    void setUp() {
        goodDoctor = new Doctor("Ryszard", "Pejardowski", "Rappology", null);
        ReflectionTestUtils.setField(goodDoctor, "id", UUID.fromString("12345678-e29b-41d4-a716-446655440000"));
        goodAccount = new DoctorAccount(goodDoctor);
        ReflectionTestUtils.setField(goodAccount, "id", UUID.fromString("00001111-e29b-41d4-a716-446655440000"));
    }

    @Nested
    class GoodTests{

        @Test
        void findById_doctorExists_returnsDto(){
            // given
            AccountDto goodAccountDto = toDto(goodAccount);
            when(doctorAccountMapper.toDto(goodAccount)).thenReturn(toDto(goodAccount));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodAccount));

            // when
            AccountDto foundAccount = doctorAccountService.findDoctorById(goodDoctor.getId());

            // then
            assertEquals(goodAccountDto, foundAccount);
        }

        @Test
        void addAccount_newAccount_returnsDto(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            AccountDto goodAccountDto = toDto(goodAccount);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.empty());
            when(doctorAccountRepository.save(any(DoctorAccount.class))).thenReturn(goodAccount);
            when(doctorAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = doctorAccountService.save(goodDoctor.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changeAccountDetails_existingAccount_returnsDto(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            AccountDto goodAccountDto = toDto(goodAccount);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodAccount));
            when(doctorAccountRepository.save(any(DoctorAccount.class))).thenReturn(goodAccount);
            when(doctorAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = doctorAccountService.save(goodDoctor.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changeEmail_accountExists_returnsDto(){
            // given
            CommandChangeEmail command = new CommandChangeEmail("abc@wp.pl");
            AccountDto goodAccountDto = toDto(goodAccount);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodAccount));
            when(doctorAccountRepository.save(any(DoctorAccount.class))).thenReturn(goodAccount);
            when(doctorAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = doctorAccountService.changeEmail(goodDoctor.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }

        @Test
        void changePassword_accountExists_returnsDto(){
            // given
            CommandChangePassword command = new CommandChangePassword("87654321");
            AccountDto goodAccountDto = toDto(goodAccount);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodAccount));
            when(doctorAccountRepository.save(any(DoctorAccount.class))).thenReturn(goodAccount);
            when(doctorAccountMapper.toDto(goodAccount)).thenReturn(goodAccountDto);

            // when
            AccountDto savedAccount = doctorAccountService.changePassword(goodDoctor.getId(), command);

            // then
            assertEquals(goodAccountDto, savedAccount);
        }
    }

    @Nested
    class BadTests{

        @Test
        void findById_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodAccount));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  doctorAccountService.findDoctorById(goodDoctor.getId()));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }

        @Test
        void addAccount_doctorDoesNotExist_throwsDoctorNotFoundException(){
            // given
            CommandAddAccount command = new CommandAddAccount("abc@wp.pl", "12345678", Role.DOCTOR);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  doctorAccountService.save(goodDoctor.getId(), command));
            assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
            verify(doctorAccountRepository, never()).save(any(DoctorAccount.class));
        }

        @Test
        void changeEmail_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            CommandChangeEmail command = new CommandChangeEmail("abc@wp.pl");
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  doctorAccountService.changeEmail(goodDoctor.getId(), command));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }

        @Test
        void changePassword_accountDoesNotExist_throwsAccountNotFoundException(){
            // given
            CommandChangePassword command = new CommandChangePassword("87654321");
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorAccountRepository.findById(goodDoctor.getId())).thenReturn(Optional.empty());

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  doctorAccountService.changePassword(goodDoctor.getId(), command));
            assertEquals(ClinicError.ACCOUNT_NOT_FOUND, exception.getError());
        }
    }

    private AccountDto toDto(DoctorAccount account){
        return new AccountDto(account.getId(), Role.DOCTOR);
    }
}