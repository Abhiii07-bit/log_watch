package com.logwatch.service;

import com.logwatch.dto.DashboardStats;
import com.logwatch.dto.LogRequest;
import com.logwatch.model.Log;
import com.logwatch.model.LogLevel;
import com.logwatch.repository.AlertRepository;
import com.logwatch.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogService {

    private final LogRepository logRepository;
    private final AlertRepository alertRepository;

    /**
     * Persist an incoming log entry.
     */
    public Log saveLog(LogRequest request) {
        Log logEntry = Log.builder()
                .serviceName(request.getServiceName())
                .level(request.getLevel())
                .message(request.getMessage())
                .host(request.getHost() != null ? request.getHost() : "unknown")
                .build();
        Log saved = logRepository.save(logEntry);
        log.info("[LOG SAVED] service={} level={} message={}",
                saved.getServiceName(), saved.getLevel(), saved.getMessage());
        return saved;
    }

    /**
     * Get paginated logs with optional filters.
     */
    public Page<Log> getLogs(String serviceName, LogLevel level, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (serviceName != null && level != null) {
            return logRepository.findByServiceNameAndLevelOrderByTimestampDesc(serviceName, level, pageable);
        } else if (serviceName != null) {
            return logRepository.findByServiceNameOrderByTimestampDesc(serviceName, pageable);
        } else if (level != null) {
            return logRepository.findByLevelOrderByTimestampDesc(level, pageable);
        }
        return logRepository.findAllByOrderByTimestampDesc(pageable);
    }

    /**
     * Get the full dashboard statistics.
     */
    public DashboardStats getDashboardStats() {
        long totalLogs  = logRepository.count();
        long errorCount = logRepository.countByLevel(LogLevel.ERROR);
        long warnCount  = logRepository.countByLevel(LogLevel.WARN);
        long infoCount  = logRepository.countByLevel(LogLevel.INFO);
        long debugCount = logRepository.countByLevel(LogLevel.DEBUG);
        double errorRate = totalLogs > 0 ? (errorCount * 100.0 / totalLogs) : 0.0;

        List<String> services = logRepository.findDistinctServiceNames();

        List<DashboardStats.ServiceHealth> serviceHealthList = services.stream()
                .map(svc -> {
                    long svcTotal  = logRepository.countByServiceName(svc);
                    long svcErrors = logRepository.countByServiceNameAndLevel(svc, LogLevel.ERROR);
                    double svcRate = svcTotal > 0 ? (svcErrors * 100.0 / svcTotal) : 0.0;
                    String status  = resolveStatus(svcRate);
                    return DashboardStats.ServiceHealth.builder()
                            .serviceName(svc)
                            .totalLogs(svcTotal)
                            .errorCount(svcErrors)
                            .errorRate(Math.round(svcRate * 10.0) / 10.0)
                            .status(status)
                            .build();
                })
                .collect(Collectors.toList());

        List<DashboardStats.AlertSummary> recentAlerts = alertRepository
                .findAllByOrderByTriggeredAtDesc(PageRequest.of(0, 10))
                .stream()
                .map(a -> DashboardStats.AlertSummary.builder()
                        .id(a.getId())
                        .serviceName(a.getServiceName())
                        .message(a.getMessage())
                        .errorCount(a.getErrorCount())
                        .threshold(a.getThreshold())
                        .triggeredAt(a.getTriggeredAt().toString())
                        .build())
                .collect(Collectors.toList());

        return DashboardStats.builder()
                .totalLogs(totalLogs)
                .errorCount(errorCount)
                .warnCount(warnCount)
                .infoCount(infoCount)
                .debugCount(debugCount)
                .errorRate(Math.round(errorRate * 10.0) / 10.0)
                .totalServices((long) services.size())
                .serviceHealth(serviceHealthList)
                .recentAlerts(recentAlerts)
                .build();
    }

    /**
     * Determine service health status based on error rate.
     * < 10% → HEALTHY, 10-30% → DEGRADED, >30% → CRITICAL
     */
    private String resolveStatus(double errorRate) {
        if (errorRate > 30) return "CRITICAL";
        if (errorRate > 10) return "DEGRADED";
        return "HEALTHY";
    }
}
