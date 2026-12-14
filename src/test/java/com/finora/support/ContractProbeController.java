package com.finora.support;

import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.error.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/_contract-probes")
public class ContractProbeController {

    public record ProbeRequest(@NotBlank String name) {}

    @PostMapping("/validation")
    void validate(@Valid @RequestBody ProbeRequest request) {}

    @GetMapping("/not-found")
    void notFound() {
        throw new ResourceNotFoundException();
    }

    @GetMapping("/conflict")
    void conflict() {
        throw new ConflictException();
    }

    @GetMapping("/forbidden")
    @PreAuthorize("hasRole('ADMIN')")
    void forbidden() {}

    @GetMapping("/boom")
    void boom() {
        throw new IllegalStateException("sensitive internal path C:\\secret");
    }
}