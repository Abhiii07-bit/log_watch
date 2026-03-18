package com.logwatch.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String serviceName;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private int errorCount;

    @Column(nullable = false)
    private int threshold;

    @Column(nullable = false)
    private LocalDateTime triggeredAt;
}
