package com.logwatch.service;

import com.logwatch.model.Alert;
import com.logwatch.model.LogLevel;
import com.logwatch.repository.AlertRepository;
import com.logwatch.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final LogRepository logRepository;
    private final AlertRepository alertRepository;

    @Value("${alert.error.threshold:5}")
    private int errorThreshold;

    @Value("${alert.window.minutes:1}")
    private int windowMinutes;

    @Value("${alert.cooldown.minutes:5}")
    private int cooldownMinutes;

    /**
     * Core method called by the scheduler.
     * Checks all services for error spikes and fires alerts if threshold exceeded.
     */
    public void checkAndAlert() {
        log.debug("[ALERT CHECK] Running error rate check at {}", LocalDateTime.now());

        List<String> services = logRepository.findDistinctServiceNames();

        for (String serviceName : services) {
            checkServiceErrors(serviceName);
        }

        // Also check global error rate
        checkGlobalErrors();
    }

    private void checkServiceErrors(String serviceName) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(windowMinutes);
        long errorCount = logRepository.countByServiceNameAndLevelAndTimestampAfter(
                serviceName, LogLevel.ERROR, since);

        if (errorCount >= errorThreshold) {
            if (isCooldownExpired(serviceName)) {
                String alertMessage = String.format(
                        "[SERVICE ALERT] 🚨 High error rate on '%s'! %d errors in last %d min (threshold: %d)",
                        serviceName, errorCount, windowMinutes, errorThreshold);
                fireAlert(serviceName, alertMessage, (int) errorCount);
            }
        }
    }

    private void checkGlobalErrors() {
        LocalDateTime since = LocalDateTime.now().minusMinutes(windowMinutes);
        long globalErrors = logRepository.countByLevelAndTimestampAfter(LogLevel.ERROR, since);

        if (globalErrors >= errorThreshold * 2L) { // global threshold is 2x
            if (isCooldownExpired("GLOBAL")) {
                String alertMessage = String.format(
                        "[GLOBAL ALERT] 🔥 System-wide error spike! %d total errors in last %d min",
                        globalErrors, windowMinutes);
                fireAlert("GLOBAL", alertMessage, (int) globalErrors);
            }
        }
    }

    private void fireAlert(String serviceName, String message, int errorCount) {
        // 1. Console alert
        log.error("╔══════════════════════════════════════════════════════╗");
        log.error("║  ⚠️  LOGWATCH ALERT TRIGGERED                        ║");
        log.error("║  {}  ║", message);
        log.error("║  Time: {}  ║", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        log.error("╚══════════════════════════════════════════════════════╝");

        // 2. Simulate email alert
        log.info("📧 [EMAIL SIMULATION] Sending alert email to: ops-team@company.com");
        log.info("   Subject: LogWatch Alert — {}", serviceName);
        log.info("   Body: {}", message);

        // 3. Persist alert to DB
        Alert alert = Alert.builder()
                .serviceName(serviceName)
                .message(message)
                .errorCount(errorCount)
                .threshold(errorThreshold)
                .triggeredAt(LocalDateTime.now())
                .build();
        alertRepository.save(alert);

        log.info("[ALERT SAVED] Alert stored to database for service: {}", serviceName);
    }

    /**
     * Check if the cooldown period has expired for a service.
     * Prevents alert spam by limiting to one alert per cooldown window.
     */
    private boolean isCooldownExpired(String serviceName) {
        Optional<Alert> lastAlert = alertRepository.findTopByServiceNameOrderByTriggeredAtDesc(serviceName);
        if (lastAlert.isEmpty()) return true;
        LocalDateTime cooldownEnd = lastAlert.get().getTriggeredAt().plusMinutes(cooldownMinutes);
        return LocalDateTime.now().isAfter(cooldownEnd);
    }

    /**
     * Get recent alerts for the dashboard.
     */
    public List<Alert> getRecentAlerts(int limit) {
        return alertRepository.findAllByOrderByTriggeredAtDesc(PageRequest.of(0, limit));
    }
}
