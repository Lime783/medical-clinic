package com.github.Lime783.medical_clinic.hospital;

import com.github.Lime783.medical_clinic.hospital.command.CommandAddHospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import com.github.Lime783.medical_clinic.hospital.mapper.HospitalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HospitalService {
    
    private final HospitalRepository hospitalRepository;
    private final HospitalMapper hospitalMapper;

    public List<HospitalDto> findAll() {
        return hospitalMapper.toDto(hospitalRepository.findAll());
    }

    public HospitalDto add(CommandAddHospital command) {
        Hospital hospitaltoAdd = hospitalMapper.toEntity(command);
        return hospitalMapper.toDto(hospitalRepository.save(hospitaltoAdd));
    }

    public void deleteById(UUID id){
        hospitalRepository.deleteById(id);
    }
}
