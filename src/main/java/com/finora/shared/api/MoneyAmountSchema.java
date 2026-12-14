package com.finora.shared.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Schema(
        type = "string",
        format = "decimal",
        example = "0.10",
        description = "Exact decimal BRL amount. Never use binary floating-point types for money.")
public @interface MoneyAmountSchema {}