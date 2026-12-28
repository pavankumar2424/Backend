package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record CreateCustomerRequest(@NotBlank String firstName,String middleName,@NotBlank String lastName,@NotNull @Past LocalDate dateOfBirth,String gender,@NotBlank @Email String email,@NotBlank String mobileNumber,String alternatePhone,String nationality,String occupation,String employmentStatus,String annualIncomeBand,@NotEmpty List<@Valid AddressRequest> addresses,List<@Valid NomineeRequest> nominees) {}
