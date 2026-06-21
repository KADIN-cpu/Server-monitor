package com.kadin.servermonitor.dto;

import com.kadin.servermonitor.model.CheckType;
import jakarta.validation.constraints.*;

public record ServerRequest(
        @NotBlank String name,
        @NotBlank String target,
        @NotNull CheckType type,
        @Min(5) int intervalSeconds,
        @Min(100) int timeoutMs,
        @Min(1) int failureThreshold
) {}
