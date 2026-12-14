package com.finora.shared.web;

import com.finora.shared.web.dto.MoneyContractSample;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/platform", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Platform")
public class PlatformContractController {

    @GetMapping("/money-sample")
    @Operation(
            summary = "Money OpenAPI sample",
            description = "Reference payload documenting exact decimal money fields in the API contract.")
    public MoneyContractSample moneySample() {
        return new MoneyContractSample("0.10");
    }
}