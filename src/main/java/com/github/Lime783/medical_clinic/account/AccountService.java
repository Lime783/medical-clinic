package com.github.Lime783.medical_clinic.account;

import com.github.Lime783.medical_clinic.account.command.CommandAddAccount;
import com.github.Lime783.medical_clinic.account.command.CommandChangeEmail;
import com.github.Lime783.medical_clinic.account.command.CommandChangePassword;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.account.mapper.AccountMapper;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import com.github.Lime783.medical_clinic.patient.dto.PatientDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final PatientRepository patientRepository;
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public AccountDto findById(UUID patientId) {
        return accountRepository.findByPatientId(patientId)
                .map(accountMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.ACCOUNT_NOT_FOUND,
                        "Account with id " + patientId + " not found"));
    }

    public AccountDto save(UUID patientId, CommandAddAccount command) {
        Patient patient = patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        Account account = accountRepository.findByPatientId(patientId).orElseGet(() -> new Account(patient));
        account.changeEmail(command.email());
        account.changePassword(command.password());
        account.setRole(command.role());
        return accountMapper.toDto(accountRepository.save(account));
    }

    public AccountDto changeEmail(UUID patientId, CommandChangeEmail command) {
        patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        Account account = accountRepository.findByPatientId(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Patient with id " + patientId + " does not have an account"));
        account.changeEmail(command.newEmail());
        return accountMapper.toDto(accountRepository.save(account));
    }

    public AccountDto changePassword(UUID patientId, CommandChangePassword command) {
        patientRepository.findById(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.PATIENT_NOT_FOUND, "Patient with id " + patientId + " not found"));
        Account account = accountRepository.findByPatientId(patientId).orElseThrow(() -> new ClinicException(
                ClinicError.ACCOUNT_NOT_FOUND, "Patient with id " + patientId + " does not have an account"));
        account.changePassword(command.newPassword());
        return accountMapper.toDto(accountRepository.save(account));
    }


//    public BookDetailsDto findByBookId(Long bookId) {
//        return bookDetailsRepository.findByBookId(bookId)
//                .map(bookDetailsMapper::toDto)
//                .orElseThrow(() -> new BookstoreException(BookstoreError.DETAILS_NOT_FOUND,
//                        "book with id " + bookId + " has no details"));
//    }

//    // PUT zakłada szczegóły, gdy książka ich nie ma, i zastępuje istniejące; save jawnie,
//    // bo bez transakcji zmiana pól nie trafiłaby do bazy
//    public BookDetailsDto save(Long bookId, BookDetailsCommand command) {
//        Book book = bookRepository.findById(bookId).orElseThrow(() -> new BookstoreException(
//                BookstoreError.BOOK_NOT_FOUND, "book with id " + bookId + " not found"));
//        BookDetails details = bookDetailsRepository.findByBookId(bookId)
//                .orElseGet(() -> new BookDetails(book));
//        details.setDescription(command.description());
//        details.setTableOfContents(command.tableOfContents());
//        details.setPageCount(command.pageCount());
//        return bookDetailsMapper.toDto(bookDetailsRepository.save(details));
//    }
}
