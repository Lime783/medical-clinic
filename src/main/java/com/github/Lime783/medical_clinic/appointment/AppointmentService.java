package com.github.Lime783.medical_clinic.appointment;

import com.github.Lime783.medical_clinic.appointment.command.CommandAddAppointment;
import com.github.Lime783.medical_clinic.appointment.dto.AppointmentDto;
import com.github.Lime783.medical_clinic.appointment.mapper.AppointmentMapper;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.DoctorRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.log.OrderAttemptLogService;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final Clock clock;

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final OrderAttemptLogService orderAttemptLogService;

    @Transactional
    public AppointmentDto add(CommandAddAppointment command) {
        try {
            validateDates(command.startTime(), command.endTime());
            Patient patient = findPatientInDatabase(command);
            Doctor doctor = findDoctorInDatabase(command);
            checkPatientOverlap(patient, command.startTime(), command.endTime());
            checkDoctorOverlap(doctor, command.startTime(), command.endTime());
            Appointment appointment = new Appointment(patient, doctor, command.startTime(), command.endTime());
            return appointmentMapper.toDto(appointmentRepository.save(appointment));
        } catch (ClinicException exception) {
            orderAttemptLogService.logFailure(command.patientId(), command.doctorId(), exception.getError().name());
            throw exception;
        }
    }

    @Transactional
    public AppointmentDto addTest(CommandAddAppointment command) {
        try {
            validateDates(command.startTime(), command.endTime());
            Patient patient = findPatientInDatabase(command);
            Doctor doctor = findDoctorInDatabase(command);
            Thread.sleep(10000);
            checkPatientOverlap(patient, command.startTime(), command.endTime());
            checkDoctorOverlap(doctor, command.startTime(), command.endTime());
            Appointment appointment = new Appointment(patient, doctor, command.startTime(), command.endTime());
            return appointmentMapper.toDto(appointmentRepository.save(appointment));
        } catch (ClinicException exception) {
            orderAttemptLogService.logFailure(command.patientId(), command.doctorId(), exception.getError().name());
            throw exception;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private void validateDates(LocalDateTime startTime, LocalDateTime endTime) {
        startsAndNotEndsImmediately(startTime, endTime);
        startsAndEndsInQuarters(startTime, endTime);
        endsAfterStarts(startTime, endTime);
        startsNotInPast(startTime);
    }

    private void startsAndNotEndsImmediately(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isEqual(endTime)) {
            throw new ClinicException(ClinicError.INVALID_APPOINTMENT_TIME,
                    "an appointment cannot start and end at the same time");
        }
    }

    private void startsAndEndsInQuarters(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.getMinute() % 15 != 0 || endTime.getMinute() % 15 != 0) {
            throw new ClinicException(ClinicError.INVALID_APPOINTMENT_TIME,
                    "an appointment cannot start or end in non quarter like hour");
        }
    }

    private void endsAfterStarts(LocalDateTime startTime, LocalDateTime endTime) {
        if (endTime.isBefore(startTime)) {
            throw new ClinicException(ClinicError.INVALID_APPOINTMENT_TIME,
                    "an appointment cannot end before it starts");
        }
    }

    private void startsNotInPast(LocalDateTime startTime) {
        if (startTime.isBefore(LocalDateTime.now(clock))) {
            throw new ClinicException(ClinicError.INVALID_APPOINTMENT_TIME,
                    "an appointment cannot start in the past");
        }
    }

    private Patient findPatientInDatabase(CommandAddAppointment command) {
        return patientRepository.findById(command.patientId()).orElseThrow(() -> new ClinicException(ClinicError.PATIENT_NOT_FOUND,
                "Patient with id " + command.patientId() + " not found"));
    }

    private Doctor findDoctorInDatabase(CommandAddAppointment command) {
        return doctorRepository.findWithLockById(command.doctorId()).orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND,
                "Doctor with id " + command.doctorId() + " not found"));
    }

    private void checkPatientOverlap(Patient patient, LocalDateTime startTime, LocalDateTime endTime) {
        if (appointmentRepository.existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(patient.getId(), endTime, startTime)) {
            throw new ClinicException(ClinicError.APPOINTMENT_OVERLAPS,
                    "Patient with ID " + patient.getId() + " has an appointment overlapping with the given one");
        }
    }

    private void checkDoctorOverlap(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        boolean overlapExists = appointmentRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(doctor.getId(), endTime, startTime);
        if (!(overlapExists)) {
            return;
        }
        Doctor fallbackDoctor = doctor.getFallbackDoctor();
        if (fallbackDoctor == null) {
            throw new ClinicException(ClinicError.APPOINTMENT_OVERLAPS,
                    "Doctor with ID " + doctor.getId() + " has an appointment overlapping with the given one");
        }
        checkFallbackDoctorAvailability(doctor, startTime, endTime);
        throw new ClinicException(ClinicError.APPOINTMENT_OVERLAPS,
                "Doctor with ID " + doctor.getId() + " has an appointment overlapping with the given one, " +
                        "you should try appointing with his fallback doctor " + doctor.getFallbackDoctor().getId() + " at this time instead");
    }

    private void checkFallbackDoctorAvailability(Doctor primaryDoctor, LocalDateTime startTime, LocalDateTime endTime) {
        boolean overlapExists = appointmentRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(primaryDoctor.getFallbackDoctor().getId(), endTime, startTime);
        if (overlapExists) {
            throw new ClinicException(ClinicError.NO_DATE_AVAILABLE,
                    String.format("There is no availability for doctor %s between %s and %s, you should try another time",
                            primaryDoctor.getId(), startTime, endTime));
        }
    }

    @Transactional(readOnly = true)
    public AppointmentDto findById(UUID id) {
        return appointmentRepository.findById(id)
                .map(appointmentMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.APPOINTMENT_NOT_FOUND,
                        "Appointment with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<AppointmentDto> findAllByPatientId(UUID patientId) {
        return appointmentMapper.toDto(appointmentRepository.findAllByPatientId(patientId));
    }

    @Transactional
    public void deleteById(UUID id) {
        appointmentRepository.deleteById(id);
    }
}