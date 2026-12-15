package com.finora.card.web;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.finora.card.PersonalCardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = false)
public class UpsertPersonalCardRequest {

    @NotBlank
    @Size(min = 1, max = 120)
    private String name;

    @NotNull
    private PersonalCardType type;

    @NotBlank
    @Pattern(regexp = "\\d{4}")
    private String lastFourDigits;

    @NotNull
    private LocalDate expirationDate;

    private Integer closingDay;
    private Integer dueDay;
    private BigDecimal creditLimit;

    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public PersonalCardType type() {
        return type;
    }

    public void setType(PersonalCardType type) {
        this.type = type;
    }

    public String lastFourDigits() {
        return lastFourDigits;
    }

    public void setLastFourDigits(String lastFourDigits) {
        this.lastFourDigits = lastFourDigits;
    }

    public LocalDate expirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public Integer closingDay() {
        return closingDay;
    }

    public void setClosingDay(Integer closingDay) {
        this.closingDay = closingDay;
    }

    public Integer dueDay() {
        return dueDay;
    }

    public void setDueDay(Integer dueDay) {
        this.dueDay = dueDay;
    }

    public BigDecimal creditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }
}