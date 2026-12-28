package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record NomineeResponse(Long id,String fullName,String relationship,LocalDate dateOfBirth,String contactNumber,Integer sharePercentage) {}
