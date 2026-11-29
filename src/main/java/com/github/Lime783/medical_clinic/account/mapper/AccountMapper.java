package com.github.Lime783.medical_clinic.account.mapper;

import com.github.Lime783.medical_clinic.account.Account;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.patient.command.CommandAddPatient;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AccountMapper {
    AccountDto toDto(Account account);

//    Account toEntity(CommandAddPatient command);
}
