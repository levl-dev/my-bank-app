package ru.yandex.practicum.mybank.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateAccountRequest(@NotBlank String fullName, @NotNull LocalDate birthDate) { }
