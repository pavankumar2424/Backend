package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record CustomerResponse(Long id,Long userId,String customerNumber,String firstName,String middleName,String lastName,LocalDate dateOfBirth,String gender,String email,String mobileNumber,String alternatePhone,String nationality,String occupation,String employmentStatus,String annualIncomeBand,String status,String riskLevel,Instant createdAt,Instant updatedAt,List<AddressResponse> addresses,List<NomineeResponse> nominees) {}
