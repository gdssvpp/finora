package com.finora.shared.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "HealthResponse", description = "Operational liveness signal")
public record HealthResponse(@Schema(example = "UP", description = "Process status") String status) {}