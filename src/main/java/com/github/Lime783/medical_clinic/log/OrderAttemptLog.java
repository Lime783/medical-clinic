package com.github.Lime783.medical_clinic.log;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "order_attempt_log")
public class OrderAttemptLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private UUID doctorId;

    @Column(nullable = false)
    private String outcome;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public OrderAttemptLog(UUID patientId, UUID doctorId, String outcome, LocalDateTime createdAt) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.outcome = outcome;
        this.createdAt = createdAt;
    }
}
