package com.github.Lime783.medical_clinic.hospital;

import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.hospital.command.CommandAddHospital;
import com.github.Lime783.medical_clinic.hospital.dto.HospitalDto;
import com.github.Lime783.medical_clinic.hospital.mapper.HospitalMapper;
import com.github.Lime783.medical_clinic.hospital_doctor.HospitalDoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalTest {

    @Mock
    private HospitalRepository hospitalRepository;
    @Mock
    private HospitalMapper hospitalMapper;
    @Mock
    private HospitalDoctorService hospitalDoctorService;
    @InjectMocks
    private HospitalService hospitalService;

    private Hospital goodHospital;

    @BeforeEach
    void setUp() {
        goodHospital = new Hospital.HospitalBuilder()
                .name("Good Hospital")
                .city("Poznan")
                .zipCode("12-345")
                .street("Poznanska")
                .buildingNumber("1")
                .build();
        ReflectionTestUtils.setField(goodHospital, "id", UUID.fromString("00000000-1234-41d4-a716-446655440000"));
    }

    @Nested
    class GoodTests {

        @Test
        void findById_hospitalExists_returnsDto() {
            // given
            HospitalDto goodHospitalDto = toDto(goodHospital);
            when(hospitalRepository.findById(goodHospital.getId())).thenReturn(Optional.of(goodHospital));
            when(hospitalMapper.toDto(goodHospital)).thenReturn(goodHospitalDto);

            // when
            HospitalDto foundHospital = hospitalService.findById(goodHospital.getId());

            // then
            assertEquals(goodHospitalDto, foundHospital);
        }

        @Test
        void findAllHospitals_moreThanOneHospitalExists_returnsListOfDtos() {
            // given
            Hospital goodHospital2 = new Hospital.HospitalBuilder()
                    .name("Gooder Hospital")
                    .city("Gdanks")
                    .zipCode("54-321")
                    .street("Gdanska")
                    .buildingNumber("2")
                    .build();
            ReflectionTestUtils.setField(goodHospital2, "id", UUID.fromString("00001234-1234-41d4-a716-446655440000"));
            List<Hospital> hospitals = List.of(goodHospital, goodHospital2);
            List<HospitalDto> expectedDtoList = List.of(toDto(goodHospital), toDto(goodHospital2));

            when(hospitalRepository.findAll()).thenReturn(hospitals);
            when(hospitalMapper.toDto(hospitals)).thenReturn(expectedDtoList);

            // when
            List<HospitalDto> foundHospitals = hospitalService.findAll();

            // then
            assertEquals(expectedDtoList, foundHospitals);
        }

        @Test
        void addToDatabase_newHospital_returnsDto(){
            // given
            CommandAddHospital command = toAddCommand(goodHospital);
            HospitalDto hospitalDto = toDto(goodHospital);
            when(hospitalRepository.save(goodHospital)).thenReturn(goodHospital);
            when(hospitalMapper.toEntity(command)).thenReturn(goodHospital);
            when(hospitalMapper.toDto(goodHospital)).thenReturn(hospitalDto);

            // when
            HospitalDto savedHospital = hospitalService.add(command);

            // then
            assertEquals(hospitalDto, savedHospital);
        }

        @Test
        void deleteFromDatabase_hospitalHasNoDoctors_deletesHospital(){
            // given
            when(hospitalDoctorService.findDoctors(goodHospital.getId())).thenReturn(List.of());

            // when
            hospitalService.deleteById(goodHospital.getId());

            // then
            verify(hospitalRepository).deleteById(goodHospital.getId());
        }
    }

    @Nested
    class BadTests {

        @Test
        void deleteFromDatabase_hospitalHasDoctors_throwsHospitalHasDoctorsException(){
            // given
            DoctorDto goodDoctorDto = new DoctorDto(UUID.fromString("12345678-e29b-41d4-a716-446655440000"), "Ryszard", "Pejardowski", "Rappology", null);
            when(hospitalDoctorService.findDoctors(goodHospital.getId())).thenReturn(List.of(goodDoctorDto));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  hospitalService.deleteById(goodHospital.getId()));
            assertEquals(ClinicError.HOSPITAL_HAS_DOCTORS, exception.getError());
            verify(hospitalRepository, never()).deleteById(any(UUID.class));
        }
    }

    private HospitalDto toDto(Hospital hospital) {
        return new HospitalDto(UUID.fromString("00000000-1234-41d4-a716-446655440000"), "Good Hospital", "Poznan", "12-345", "Poznanska", "1");
    }

    private CommandAddHospital toAddCommand(Hospital hospital) {
        return new CommandAddHospital("Good Hospital", "Poznan", "12-345", "Poznanska", "1");
    }
}