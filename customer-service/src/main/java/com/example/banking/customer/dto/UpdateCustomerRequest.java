package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record UpdateCustomerRequest(@NotBlank String firstName,String middleName,@NotBlank String lastName,String alternatePhone,String occupation,String employmentStatus,String annualIncomeBand) {}
