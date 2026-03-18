package com.logwatch.dto;

import com.logwatch.model.LogLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LogRequest {

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotNull(message = "Log level is required (DEBUG, INFO, WARN, ERROR)")
    private LogLevel level;

    @NotBlank(message = "Message is required")
    private String message;

    private String host;
}
