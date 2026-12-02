package com.github.Lime783.medical_clinic.account.patient_account.mapper;

import com.github.Lime783.medical_clinic.account.dto.AccountDto;
import com.github.Lime783.medical_clinic.account.patient_account.PatientAccount;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientAccountMapper {
    AccountDto toDto(PatientAccount patientAccount);
}
