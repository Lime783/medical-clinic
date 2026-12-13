package com.github.Lime783.medical_clinic.account.doctor_account.mapper;

import com.github.Lime783.medical_clinic.account.doctor_account.DoctorAccount;
import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DoctorAccountMapper {
    AccountDto toDto(DoctorAccount doctorAccount);
}
