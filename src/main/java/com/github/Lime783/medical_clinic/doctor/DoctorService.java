package com.github.Lime783.medical_clinic.doctor;


import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.doctor.mapper.DoctorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    public List<DoctorDto> findAll() {
        return doctorMapper.toDto(doctorRepository.findAll());
    }

    public DoctorDto add(CommandAddDoctor command) {
        Doctor doctorToAdd = doctorMapper.toEntity(command);
        return doctorMapper.toDto(doctorRepository.save(doctorToAdd));
    }

    public void deleteById(UUID id){
        doctorRepository.deleteById(id);
    }
}
