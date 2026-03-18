package com.logwatch.repository;

import com.logwatch.model.Alert;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // Get most recent alert for a service (for cooldown check)
    Optional<Alert> findTopByServiceNameOrderByTriggeredAtDesc(String serviceName);

    // Get recent alerts for dashboard
    List<Alert> findAllByOrderByTriggeredAtDesc(Pageable pageable);

    // Alerts since a time
    List<Alert> findByTriggeredAtAfterOrderByTriggeredAtDesc(LocalDateTime since);

    long countByTriggeredAtAfter(LocalDateTime since);
}
