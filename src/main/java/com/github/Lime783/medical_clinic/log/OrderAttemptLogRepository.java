package com.github.Lime783.medical_clinic.log;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAttemptLogRepository extends JpaRepository<OrderAttemptLog, Long> {
}

