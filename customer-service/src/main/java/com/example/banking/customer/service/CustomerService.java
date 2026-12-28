package com.example.banking.customer.service;

import com.example.banking.customer.dto.*;
import org.springframework.data.domain.*;

public interface CustomerService {
	CustomerResponse create(Long userId, CreateCustomerRequest request);

	CustomerResponse me(Long userId);

	CustomerResponse get(Long id, Long userId, boolean staff);

	CustomerResponse update(Long userId, UpdateCustomerRequest request);

	AddressResponse addAddress(Long userId, AddressRequest request);

	void deleteAddress(Long userId, Long addressId);

	NomineeResponse addNominee(Long userId, NomineeRequest request);

	void deleteNominee(Long userId, Long nomineeId);

	Page<CustomerResponse> list(Pageable pageable);

	CustomerResponse changeStatus(Long customerId, StatusRequest request);
}
