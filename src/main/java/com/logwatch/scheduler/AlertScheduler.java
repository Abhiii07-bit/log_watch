package com.logwatch.scheduler;

import com.logwatch.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertScheduler {

    private final AlertService alertService;

    @Value("${alert.error.threshold:5}")
    private int threshold;

    @Value("${alert.window.minutes:1}")
    private int windowMinutes;

    /**
     * Runs every 30 seconds (configurable via alert.scheduler.interval).
     * Scans all services for error spikes and fires alerts when threshold exceeded.
     */
    @Scheduled(fixedRateString = "${alert.scheduler.interval:30000}")
    public void runAlertCheck() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        log.debug("[SCHEDULER] Alert check at {} — threshold={} errors/{} min",
                time, threshold, windowMinutes);
        alertService.checkAndAlert();
    }
}
