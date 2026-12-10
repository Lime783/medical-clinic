package com.github.Lime783.medical_clinic.appointment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findAllByPatientId(UUID id);

    boolean existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID patientId, LocalDateTime endTime, LocalDateTime startTime);


    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId, LocalDateTime endTime, LocalDateTime startTime);

    boolean existsByPatientId(UUID patientId);

    boolean existsByDoctorId(UUID doctorId);
}
