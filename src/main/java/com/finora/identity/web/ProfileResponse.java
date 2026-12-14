package com.finora.identity.web;

import java.time.LocalDate;

public record ProfileResponse(String id, String name, String email, LocalDate birthDate) {}