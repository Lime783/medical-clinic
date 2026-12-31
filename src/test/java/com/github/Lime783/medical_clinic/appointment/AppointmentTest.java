package com.github.Lime783.medical_clinic.appointment;

import com.github.Lime783.medical_clinic.appointment.command.CommandAddAppointment;
import com.github.Lime783.medical_clinic.appointment.dto.AppointmentDto;
import com.github.Lime783.medical_clinic.appointment.mapper.AppointmentMapper;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.DoctorRepository;
import com.github.Lime783.medical_clinic.log.OrderAttemptLogService;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private AppointmentMapper appointmentMapper;
    @Mock
    private Clock clock;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private OrderAttemptLogService orderAttemptLogService;
    @InjectMocks
    private AppointmentService appointmentService;

    private Patient goodPatient;
    private Doctor goodDoctor;
    private Appointment goodAppointment;

    @BeforeEach
    void setUp() {
        goodPatient = new Patient("123456789", "Jan", "Pan", "111444777", LocalDate.of(1970, 1, 2));
        goodDoctor = new Doctor("Ryszard", "Pejardowski", "Rappology", null);
        LocalDateTime startTime = LocalDateTime.of(2020, 1, 1, 12, 0);
        LocalDateTime endTime = LocalDateTime.of(2020, 1, 1, 13, 0);
        goodAppointment = new Appointment(goodPatient, goodDoctor, startTime, endTime);
    }

    @Nested
    class GoodTests {

        @Test
        void addToDatabase_noObstacles_returnsDto() {
            // given
            LocalDateTime startTime = LocalDateTime.of(2020, 1, 1, 12, 0);
            LocalDateTime endTime = LocalDateTime.of(2020, 1, 1, 13, 0);
            CommandAddAppointment command = new CommandAddAppointment(goodPatient.getId(), goodDoctor.getId(), startTime, endTime);

            when(clock.getZone()).thenReturn(ZoneId.of("Europe/Warsaw"));
            when(clock.instant()).thenReturn(Instant.parse("2020-01-01T11:00:00Z"));
            when(patientRepository.findById(goodPatient.getId())).thenReturn(Optional.of(goodPatient));
            when(doctorRepository.findWithLockById(goodDoctor.getId())).thenReturn(Optional.of(goodDoctor));
            when(appointmentRepository.existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(goodPatient.getId(), endTime, startTime)).thenReturn(Boolean.FALSE);
            when(appointmentRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(goodDoctor.getId(), endTime, startTime)).thenReturn(Boolean.FALSE);
            when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

            AppointmentDto appointmentDto = new AppointmentDto(UUID.fromString("22222222-1111-41d4-a716-446655440000"), goodPatient.getId(), goodDoctor.getId(), startTime, endTime);
            when(appointmentMapper.toDto(any(Appointment.class))).thenReturn(appointmentDto);

            // when
            AppointmentDto savedAppointment = appointmentService.add(command);

            // then
            assertEquals(appointmentDto, savedAppointment);
        }

        @Test
        void findById_appointmentExists_returnsDto() {
            // given
            AppointmentDto goodAppointmentDto = toDto(goodAppointment);
            when(appointmentRepository.findById(UUID.fromString("99999999-e29b-41d4-a716-446655440000"))).thenReturn(Optional.of(goodAppointment));
            when(appointmentMapper.toDto(goodAppointment)).thenReturn(goodAppointmentDto);

            // when
            AppointmentDto foundAppointment = appointmentService.findById(UUID.fromString("99999999-e29b-41d4-a716-446655440000"));

            // then
            assertEquals(goodAppointmentDto, foundAppointment);
        }

        @Test
        void deleteById_appointmentExists_deletesAppointment() {
            // when
            appointmentService.deleteById(UUID.fromString("99999999-e29b-41d4-a716-446655440000"));

            // then
            verify(appointmentRepository).deleteById(UUID.fromString("99999999-e29b-41d4-a716-446655440000"));
        }
    }

    private AppointmentDto toDto(Appointment appointment) {
        return new AppointmentDto(UUID.fromString("99999999-e29b-41d4-a716-446655440000"), goodPatient.getId(), goodDoctor.getId(), appointment.getStartTime(), appointment.getEndTime());
    }
}