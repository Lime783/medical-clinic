package com.github.Lime783.medical_clinic.patient;

import com.github.Lime783.medical_clinic.appointment.AppointmentRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.command.CommandAddPatient;
import com.github.Lime783.medical_clinic.patient.command.CommandUpdatePatient;
import com.github.Lime783.medical_clinic.patient.dto.PatientDto;
import com.github.Lime783.medical_clinic.patient.mapper.PatientMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PatientMapper patientMapper;
    @Mock
    private AppointmentRepository appointmentRepository;
    @InjectMocks
    private PatientService patientService;

    private Patient goodPatient;

    @BeforeEach
    void setUp() {
        goodPatient = new Patient.PatientBuilder()
                .idCardNo("123456789")
                .firstName("Jan")
                .lastName("Pan")
                .phoneNumber("111444777")
                .birthday(LocalDate.of(1970, 1, 2))
                .build();
    }

    @Nested
    class goodTests {

        @Test
        void findByEmail_patientExists_returnsDto() {
            // given
            PatientDto goodPatientDto = toDto(goodPatient);
            when(patientRepository.findByPhoneNumber("111444777")).thenReturn(Optional.of(goodPatient));
            when(patientMapper.toDto(goodPatient)).thenReturn(goodPatientDto);

            // when
            PatientDto foundPatient = patientService.findByPhoneNumber("111444777");

            // then
            assertEquals(goodPatientDto, foundPatient);
        }

        @Test
        void findAllPatients_moreThanOnePatientExists_returnsListOfDtos() {
            // given
            Patient goodPatient2 = new Patient.PatientBuilder()
                    .idCardNo("987654321")
                    .firstName("Jan")
                    .lastName("Pan")
                    .phoneNumber("222333444")
                    .birthday(LocalDate.of(1970, 1, 2))
                    .build();
            List<Patient> patients = List.of(goodPatient, goodPatient2);
            List<PatientDto> expectedDtoList = List.of(toDto(goodPatient), toDto(goodPatient2));

            when(patientRepository.findAll()).thenReturn(patients);
            when(patientMapper.toDto(patients)).thenReturn(expectedDtoList);

            // when
            List<PatientDto> foundPatients = patientService.findAll();

            // then
            assertEquals(expectedDtoList, foundPatients);
        }

        @Test
        void addToDatabase_newPatient_returnsDto() {
            // given
            CommandAddPatient command = toAddCommand(goodPatient);
            PatientDto patientDto = toDto(goodPatient);
            when(patientRepository.findByPhoneNumber(goodPatient.getPhoneNumber())).thenReturn(Optional.empty());
            when(patientRepository.save(any(Patient.class))).thenReturn(goodPatient);
            when(patientMapper.toEntity(command)).thenReturn(goodPatient);
            when(patientMapper.toDto(goodPatient)).thenReturn(patientDto);

            // when
            PatientDto savedPatient = patientService.add(command);

            // then
            assertEquals(patientDto, savedPatient);
        }

        @Test
        void deleteFromDatabase_patientExistsAndHasNoAppointments_deletesPatient() {
            // given
            when(appointmentRepository.existsByPatientId(goodPatient.getId())).thenReturn(false);
            when(patientRepository.findByPhoneNumber(goodPatient.getPhoneNumber())).thenReturn(Optional.of(goodPatient));

            // when
            patientService.deleteByPhoneNumber(goodPatient.getPhoneNumber());

            // then
            verify(patientRepository).deleteByPhoneNumber(goodPatient.getPhoneNumber());
        }

        @Test
        void updateInfo_patientExists_returnsDto() {
            // given
            String newIdCardNo = "987654321";
            String newFirstName = "Anna";
            String newLastName = "Panna";
            String newPhoneNumber = "333222111";
            LocalDate newBirthday = LocalDate.of(1970, 1, 1);

            CommandUpdatePatient command = new CommandUpdatePatient(newIdCardNo, newFirstName, newLastName, newPhoneNumber, newBirthday);
            when(patientRepository.findByPhoneNumber(goodPatient.getPhoneNumber())).thenReturn(Optional.of(goodPatient));

            // when
            PatientDto patientDto = patientService.update(goodPatient.getPhoneNumber(), command);

            // then
            assertEquals(newIdCardNo, goodPatient.getIdCardNo());
            assertEquals(newFirstName, goodPatient.getFirstName());
            assertEquals(newLastName, goodPatient.getLastName());
            assertEquals(newPhoneNumber, goodPatient.getPhoneNumber());
            assertEquals(newBirthday, goodPatient.getBirthday());
        }
    }

    @Nested
    class BadTests{

        @Test
        void addToDatabase_patientExists_throwsPatientAlreadyExistsException() {
            // given
            CommandAddPatient command = toAddCommand(goodPatient);
            when(patientRepository.findByPhoneNumber(goodPatient.getPhoneNumber())).thenReturn(Optional.of(goodPatient));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientService.add(command));
            assertEquals(ClinicError.PATIENT_ALREADY_EXISTS, exception.getError());
            verify(patientRepository, never()).save(any(Patient.class));
        }

        @Test
        void deleteFromDatabase_patientHasAppointment_throwsPatientHasAppointmentException() {
            // given
            when(appointmentRepository.existsByPatientId(goodPatient.getId())).thenReturn(true);
            when(patientRepository.findByPhoneNumber(goodPatient.getPhoneNumber())).thenReturn(Optional.of(goodPatient));

            // when + then
            ClinicException exception = assertThrows(ClinicException.class,
                    () ->  patientService.deleteByPhoneNumber(goodPatient.getPhoneNumber()));
            assertEquals(ClinicError.PATIENT_HAS_APPOINTMENTS, exception.getError());
            verify(patientRepository, never()).deleteByPhoneNumber(any(String.class));
        }
    }

    private PatientDto toDto(Patient patient) {
        return new PatientDto(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"), patient.getFirstName(), patient.getLastName(), patient.getPhoneNumber(), patient.getBirthday());
    }

    private CommandAddPatient toAddCommand(Patient patient) {
        return new CommandAddPatient(patient.getIdCardNo(), patient.getFirstName(), patient.getLastName(), patient.getPhoneNumber(), patient.getBirthday());
    }

}