package com.finora.shared.web;

import com.finora.shared.web.dto.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Platform")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Operational health", description = "Reports whether the process can serve traffic. No authentication required.")
    public HealthResponse health() {
        return new HealthResponse("UP");
    }
}