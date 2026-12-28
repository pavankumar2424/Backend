package com.example.banking.customer.dto;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.*;import java.util.*;
public record AddressResponse(Long id,String type,String line1,String line2,String city,String state,String postalCode,String country,boolean primaryAddress) {}
