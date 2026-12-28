package com.example.banking.customer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record AddressRequest(@NotBlank String type, @NotBlank String line1, String line2, @NotBlank String city,
		@NotBlank String state, @NotBlank @Pattern(regexp = "[0-9]{6}") String postalCode, @NotBlank String country,
		boolean primaryAddress) {
}
