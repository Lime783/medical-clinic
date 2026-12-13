package com.github.Lime783.medical_clinic.log;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderAttemptLogService {
    private final OrderAttemptLogRepository orderAttemptLogRepository;
    private final Clock clock;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(UUID patientId, UUID doctorId, String outcome) {
        orderAttemptLogRepository.save(
                new OrderAttemptLog(patientId, doctorId, outcome, LocalDateTime.now(clock)));
    }
}
