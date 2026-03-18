package com.logwatch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalLogs;
    private long errorCount;
    private long warnCount;
    private long infoCount;
    private long debugCount;
    private double errorRate;          // percentage
    private long totalServices;
    private List<ServiceHealth> serviceHealth;
    private List<AlertSummary> recentAlerts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceHealth {
        private String serviceName;
        private long totalLogs;
        private long errorCount;
        private double errorRate;
        private String status; // HEALTHY, DEGRADED, CRITICAL
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertSummary {
        private Long id;
        private String serviceName;
        private String message;
        private int errorCount;
        private int threshold;
        private String triggeredAt;
    }
}
