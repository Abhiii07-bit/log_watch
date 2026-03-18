package com.logwatch.controller;

import com.logwatch.dto.DashboardStats;
import com.logwatch.dto.LogRequest;
import com.logwatch.model.Alert;
import com.logwatch.model.Log;
import com.logwatch.model.LogLevel;
import com.logwatch.service.AlertService;
import com.logwatch.service.LogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LogController {

    private final LogService logService;
    private final AlertService alertService;

    // ─────────────────────────────────────────────────────────
    // POST /api/logs — Ingest a new log entry
    // ─────────────────────────────────────────────────────────
    @PostMapping("/logs")
    public ResponseEntity<Log> ingestLog(@Valid @RequestBody LogRequest request) {
        Log saved = logService.saveLog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/logs — Get all logs (paginated, filterable)
    // Query params: service, level, page (default 0), size (default 50)
    // ─────────────────────────────────────────────────────────
    @GetMapping("/logs")
    public ResponseEntity<Page<Log>> getLogs(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) LogLevel level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Page<Log> logs = logService.getLogs(service, level, page, size);
        return ResponseEntity.ok(logs);
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/dashboard — Aggregate dashboard statistics
    // ─────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboard() {
        return ResponseEntity.ok(logService.getDashboardStats());
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/alerts — Recent alert history
    // ─────────────────────────────────────────────────────────
    @GetMapping("/alerts")
    public ResponseEntity<List<Alert>> getAlerts(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(alertService.getRecentAlerts(limit));
    }

    // ─────────────────────────────────────────────────────────
    // GET /api/health — Simple health check
    // ─────────────────────────────────────────────────────────
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "LogWatch",
                "version", "1.0.0"
        ));
    }
}
