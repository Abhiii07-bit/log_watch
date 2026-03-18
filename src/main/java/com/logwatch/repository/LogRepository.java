package com.logwatch.repository;

import com.logwatch.model.Log;
import com.logwatch.model.LogLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {

    // Count errors in a time window for a specific service
    long countByLevelAndTimestampAfter(LogLevel level, LocalDateTime since);

    // Count errors per service in a time window
    long countByServiceNameAndLevelAndTimestampAfter(String serviceName, LogLevel level, LocalDateTime since);

    // Get recent logs, newest first
    Page<Log> findAllByOrderByTimestampDesc(Pageable pageable);

    // Filter logs by service
    Page<Log> findByServiceNameOrderByTimestampDesc(String serviceName, Pageable pageable);

    // Filter logs by level
    Page<Log> findByLevelOrderByTimestampDesc(LogLevel level, Pageable pageable);

    // Count by service name
    long countByServiceName(String serviceName);

    // Count by service and level
    long countByServiceNameAndLevel(String serviceName, LogLevel level);

    // Get all distinct service names
    @Query("SELECT DISTINCT l.serviceName FROM Log l ORDER BY l.serviceName")
    List<String> findDistinctServiceNames();

    // Count logs per level
    long countByLevel(LogLevel level);

    // Get logs since a certain time
    List<Log> findByTimestampAfterOrderByTimestampDesc(LocalDateTime since);

    // Filter by service AND level
    Page<Log> findByServiceNameAndLevelOrderByTimestampDesc(String serviceName, LogLevel level, Pageable pageable);
}
