package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record NomineeRequest(@NotBlank String fullName,@NotBlank String relationship,@NotNull @Past LocalDate dateOfBirth,@NotBlank String contactNumber,@NotNull @Min(1) @Max(100) Integer sharePercentage) {}
