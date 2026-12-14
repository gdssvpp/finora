package com.finora.shared.web.dto;

import com.finora.shared.api.MoneyAmountSchema;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "MoneyContractSample",
        description =
                "Contract sample returned by GET /api/v1/platform/money-sample. Documents how money fields appear in OpenAPI; not a ledger endpoint.")
public record MoneyContractSample(
        @MoneyAmountSchema String sampleAmount) {}