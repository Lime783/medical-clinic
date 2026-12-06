package com.github.Lime783.medical_clinic.appointment;

import com.github.Lime783.medical_clinic.appointment.command.CommandAddAppointment;
import com.github.Lime783.medical_clinic.appointment.dto.AppointmentDto;
import com.github.Lime783.medical_clinic.appointment.mapper.AppointmentMapper;
import com.github.Lime783.medical_clinic.doctor.Doctor;
import com.github.Lime783.medical_clinic.doctor.DoctorRepository;
import com.github.Lime783.medical_clinic.exceptions.ClinicError;
import com.github.Lime783.medical_clinic.exceptions.ClinicException;
import com.github.Lime783.medical_clinic.patient.Patient;
import com.github.Lime783.medical_clinic.patient.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    public AppointmentDto add(CommandAddAppointment command) {
        validateDates(command.startTime(), command.endTime());
        Patient patient = findPatientInDatabase(command);
        Doctor doctor = findDoctorInDatabase(command);
        checkPatientOverlap(command.patientId(), command.startTime(), command.endTime());
        checkDoctorOverlap(command.doctorId(), command.startTime(), command.endTime());
        Appointment appointment = new Appointment(patient, doctor, command.startTime(), command.endTime());
        return appointmentMapper.toDto(appointmentRepository.save(appointment));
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
        return doctorRepository.findById(command.doctorId()).orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND,
                "Doctor with id " + command.doctorId() + " not found"));
    }

    private void checkPatientOverlap(UUID patientId, LocalDateTime startTime, LocalDateTime endTime) {
        if (appointmentRepository.existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(patientId, endTime, startTime)) {
            throw new ClinicException(ClinicError.APPOINTMENT_OVERLAPS,
                    "Patient with ID " + patientId + " has an appointment overlapping with the given one");
        }
    }

    private void checkDoctorOverlap(UUID doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        if (appointmentRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(doctorId, endTime, startTime)) {
            throw new ClinicException(ClinicError.APPOINTMENT_OVERLAPS,
                    "Doctor with ID " + doctorId + " has an appointment overlapping with the given one");
        }
    }

    public AppointmentDto findById(UUID id) {
        return appointmentRepository.findById(id)
                .map(appointmentMapper::toDto)
                .orElseThrow(() -> new ClinicException(ClinicError.APPOINTMENT_NOT_FOUND,
                        "Appointment with id " + id + " not found"));
    }

    public List<AppointmentDto> findAllByPatientId(UUID patientId) {
        return appointmentMapper.toDto(appointmentRepository.findAllByPatientId(patientId));
    }

    public void deleteById(UUID id) {
        appointmentRepository.deleteById(id);
    }
}