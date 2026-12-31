package com.github.Lime783.medical_clinic.doctor;

import com.github.Lime783.medical_clinic.appointment.AppointmentRepository;
import com.github.Lime783.medical_clinic.doctor.command.CommandAddDoctor;
import com.github.Lime783.medical_clinic.doctor.command.CommandChangeFallbackDoctor;
import com.github.Lime783.medical_clinic.doctor.dto.DoctorDto;
import com.github.Lime783.medical_clinic.doctor.mapper.DoctorMapper;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorTest {

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DoctorMapper doctorMapper;
    @Mock
    private AppointmentRepository appointmentRepository;
    @InjectMocks
    private DoctorService doctorService;

    private Doctor goodDoctor;

    @BeforeEach
    void setUp() {
        goodDoctor = new Doctor.DoctorBuilder()
                .name("Ryszard")
                .surname("Pejowski")
                .specialization("Cardiology")
                .build();
        ReflectionTestUtils.setField(goodDoctor, "id", UUID.fromString("12345678-e29b-41d4-a716-446655440000"));
    }

    @Nested
    class goodTests {

        @Test
        void findAll_moreThanOneDoctorExists_returnsListOfDtos() {
            // given
            Doctor goodDoctor2 = new Doctor.DoctorBuilder()
                    .name("Pejard")
                    .surname("Ryszardowski")
                    .specialization("Rappology")
                    .build();
            List<Doctor> doctors = List.of(goodDoctor, goodDoctor2);
            List<DoctorDto> excpectedDtoList = List.of(toDto(goodDoctor), toDto(goodDoctor2));

            when(doctorRepository.findAll()).thenReturn(doctors);
            when(doctorMapper.toDto(doctors)).thenReturn(excpectedDtoList);

            // when
            List<DoctorDto> foundDoctors = doctorService.findAll();

            // then
            assertEquals(excpectedDtoList, foundDoctors);
        }

        @Test
        void addToDatabase_newDoctor_returnsDto() {
            // given
            CommandAddDoctor command = toAddCommand(goodDoctor);
            DoctorDto doctorDto = toDto(goodDoctor);
            when(doctorRepository.save(any(Doctor.class))).thenReturn(goodDoctor);
            when(doctorMapper.toEntity(command)).thenReturn(goodDoctor);
            when(doctorMapper.toDto(goodDoctor)).thenReturn(doctorDto);

            // when
            DoctorDto savedDoctor = doctorService.add(command);

            // then
            assertEquals(doctorDto, savedDoctor);
        }

        @Test
        void deleteFromDatabase_doctorExistsAndHasNoAppointments_deletesDoctor() {
            // given
            when(appointmentRepository.existsByDoctorId(goodDoctor.getId())).thenReturn(false);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));

            // when
            doctorService.deleteById(goodDoctor.getId());

            // then
            verify(doctorRepository).deleteById(goodDoctor.getId());
        }

        @Test
        void changeFallbackDoctor_hasNoFallbackDoctorsAndWouldNotCreateCircularDependency_returnsDto() {
            // given
            Doctor goodDoctor2 = new Doctor.DoctorBuilder()
                    .name("Pejard")
                    .surname("Ryszardowski")
                    .specialization("Rappology")
                    .build();

            ReflectionTestUtils.setField(goodDoctor2, "id", UUID.fromString("87654321-e29b-41d4-a716-446655440000"));

            CommandChangeFallbackDoctor command = new CommandChangeFallbackDoctor(goodDoctor2.getId());

            when(doctorRepository.findById(goodDoctor.getId()))
                    .thenReturn(Optional.of(goodDoctor));

            when(doctorRepository.findById(goodDoctor2.getId()))
                    .thenReturn(Optional.of(goodDoctor2));

            // when
            doctorService.changeFallbackDoctor(goodDoctor.getId(), command);

            // then
            assertEquals(goodDoctor2, goodDoctor.getFallbackDoctor());
        }
    }

    @Nested
    class BadTests {

        @Test
        void deleteFromDatabase_doctorHasAppointment_throwsDoctorHasAppointmentException() {
            // given
            when(appointmentRepository.existsByDoctorId(goodDoctor.getId())).thenReturn(true);
            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () -> doctorService.deleteById(goodDoctor.getId()));
            assertEquals(ClinicError.DOCTOR_HAS_APPOINTMENTS, exception.getError());
            verify(doctorRepository, never()).deleteById(any(UUID.class));
        }

        @Test
        void deleteFromDatabase_doctorIsSomeonesFallbackDoctor_throwsDoctorIsFallbackDoctorException() {
            // given
            Doctor goodDoctor2 = new Doctor.DoctorBuilder()
                    .name("Pejard")
                    .surname("Ryszardowski")
                    .specialization("Rappology")
                    .fallbackDoctor(goodDoctor)
                    .build();
            ReflectionTestUtils.setField(goodDoctor2, "id", UUID.fromString("87654321-e29b-41d4-a716-446655440000"));

            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorRepository.existsByFallbackDoctorId(goodDoctor.getId())).thenReturn(true);

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () -> doctorService.deleteById(goodDoctor.getId()));
            assertEquals(ClinicError.DOCTOR_IS_FALLBACK_DOCTOR, exception.getError());
            verify(doctorRepository, never()).deleteById(any(UUID.class));
        }

        @Test
        void changeFallbackDoctor_changeToOneself_throwsDoctorSelfAssignedException() {
            // given
            CommandChangeFallbackDoctor command = new CommandChangeFallbackDoctor(goodDoctor.getId());

            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () -> doctorService.changeFallbackDoctor(goodDoctor.getId(), command));
            assertEquals(ClinicError.DOCTOR_SELF_ASSIGNED, exception.getError());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        void changeFallbackDoctor_createCircularDependency_throwsCircularFallbacksException() {
            // given
            Doctor goodDoctor2 = new Doctor.DoctorBuilder()
                    .name("Pejard")
                    .surname("Ryszardowski")
                    .specialization("Rappology")
                    .fallbackDoctor(goodDoctor)
                    .build();
            CommandChangeFallbackDoctor command = new CommandChangeFallbackDoctor(goodDoctor2.getId());

            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorRepository.findById(goodDoctor2.getId())).thenReturn(Optional.of(goodDoctor2));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () -> doctorService.changeFallbackDoctor(goodDoctor.getId(), command));
            assertEquals(ClinicError.CIRCULAR_FALLBACKS, exception.getError());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }

        @Test
        void changeFallbackDoctor_fallbackDoctorIsSomeonesElseFallback_throwsDoctorAlreadyAssignedException() {
            // given
            Doctor goodDoctor2 = new Doctor.DoctorBuilder()
                    .name("Pejard")
                    .surname("Ryszardowski")
                    .specialization("Rappology")
                    .build();
            CommandChangeFallbackDoctor command = new CommandChangeFallbackDoctor(goodDoctor2.getId());

            when(doctorRepository.findById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(doctorRepository.findById(goodDoctor2.getId())).thenReturn(Optional.of(goodDoctor2));
            when(doctorRepository.existsByFallbackDoctorId(goodDoctor2.getId())).thenReturn(true);

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () -> doctorService.changeFallbackDoctor(goodDoctor.getId(), command));
            assertEquals(ClinicError.DOCTOR_ALREADY_ASSIGNED, exception.getError());
            verify(doctorRepository, never()).save(any(Doctor.class));
        }
    }

    private DoctorDto toDto(Doctor doctor) {
        return new DoctorDto(UUID.fromString("12345678-e29b-41d4-a716-446655440000"),
                doctor.getName(),
                doctor.getSurname(),
                doctor.getSpecialization(),
                doctor.getFallbackDoctor() != null ?
                        doctor.getFallbackDoctor().getId()
                        : null);
    }

    private CommandAddDoctor toAddCommand(Doctor doctor) {
        return new CommandAddDoctor(doctor.getName(),
                doctor.getSurname(),
                doctor.getSpecialization(),
                doctor.getFallbackDoctor() != null ?
                        doctor.getFallbackDoctor().getId()
                        : null);
    }
}
