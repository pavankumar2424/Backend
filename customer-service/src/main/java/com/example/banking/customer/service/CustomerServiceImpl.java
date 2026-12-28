package com.example.banking.customer.service;

import com.example.banking.customer.dto.*;
import com.example.banking.customer.entity.*;
import com.example.banking.customer.repository.*;
import com.example.banking.customer.exception.ApiException;
import com.example.banking.customer.client.AuthClient;
import com.example.banking.customer.client.KycClient;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customers;
    private final AuthClient authClient;
    private final KycClient kycClient;

    public CustomerServiceImpl(
            CustomerRepository customers,
            AuthClient authClient,
            KycClient kycClient) {

        this.customers = customers;
        this.authClient = authClient;
        this.kycClient = kycClient;
    }

    private ApiException notFound() {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                "Customer not found");
    }

    private Customer own(Long uid) {
        return customers.findByUserId(uid)
                .orElseThrow(this::notFound);
    }

    private void validateAddresses(List<AddressRequest> requests) {

        long count = requests.stream()
                .filter(AddressRequest::primaryAddress)
                .count();

        if (count != 1) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Exactly one primary address is required");
        }
    }

    private void validateNominees(List<NomineeRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            return;
        }

        int sum = requests.stream()
                .mapToInt(NomineeRequest::sharePercentage)
                .sum();

        if (sum != 100) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Nominee share percentages must total 100");
        }
    }

    private CustomerAddress address(AddressRequest r) {

        CustomerAddress a = new CustomerAddress();

        a.type = r.type();
        a.line1 = r.line1();
        a.line2 = r.line2();
        a.city = r.city();
        a.state = r.state();
        a.postalCode = r.postalCode();
        a.country = r.country();
        a.primaryAddress = r.primaryAddress();

        return a;
    }

    private CustomerNominee nominee(NomineeRequest r) {

        CustomerNominee n = new CustomerNominee();

        n.fullName = r.fullName();
        n.relationship = r.relationship();
        n.dateOfBirth = r.dateOfBirth();
        n.contactNumber = r.contactNumber();
        n.sharePercentage = r.sharePercentage();

        return n;
    }

    private AddressResponse addressDto(CustomerAddress a) {

        return new AddressResponse(
                a.id,
                a.type,
                a.line1,
                a.line2,
                a.city,
                a.state,
                a.postalCode,
                a.country,
                a.primaryAddress);
    }

    private NomineeResponse nomineeDto(CustomerNominee n) {

        return new NomineeResponse(
                n.id,
                n.fullName,
                n.relationship,
                n.dateOfBirth,
                n.contactNumber,
                n.sharePercentage);
    }

    private CustomerResponse dto(Customer c) {

        return new CustomerResponse(
                c.id,
                c.userId,
                c.customerNumber,
                c.firstName,
                c.middleName,
                c.lastName,
                c.dateOfBirth,
                c.gender,
                c.email,
                c.mobileNumber,
                c.alternatePhone,
                c.nationality,
                c.occupation,
                c.employmentStatus,
                c.annualIncomeBand,
                c.status,
                c.riskLevel,
                c.createdAt,
                c.updatedAt,
                c.addresses.stream()
                        .map(this::addressDto)
                        .toList(),
                c.nominees.stream()
                        .map(this::nomineeDto)
                        .toList());
    }

    // CREATE CUSTOMER
    @Override
    @Transactional
    public CustomerResponse create(
            Long uid,
            CreateCustomerRequest r) {

        if (customers.existsByUserId(uid)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Customer profile already exists");
        }

        validateAddresses(r.addresses());
        validateNominees(r.nominees());

        Customer c = new Customer();

        c.userId = uid;
        c.customerNumber = "CIF-" + UUID.randomUUID();
        c.firstName = r.firstName();
        c.middleName = r.middleName();
        c.lastName = r.lastName();
        c.dateOfBirth = r.dateOfBirth();
        c.gender = r.gender();
        c.email = r.email();
        c.mobileNumber = r.mobileNumber();
        c.alternatePhone = r.alternatePhone();
        c.nationality = r.nationality();
        c.occupation = r.occupation();
        c.employmentStatus = r.employmentStatus();
        c.annualIncomeBand = r.annualIncomeBand();

        r.addresses().forEach(
                a -> c.addAddress(address(a)));

        if (r.nominees() != null) {
            r.nominees().forEach(
                    n -> c.addNominee(nominee(n)));
        }

        customers.saveAndFlush(c);

        return dto(c);
    }

    // GET OWN CUSTOMER
    @Override
    @Transactional(readOnly = true)
    public CustomerResponse me(Long uid) {
        return dto(own(uid));
    }

    // GET CUSTOMER BY ID
    @Override
    @Transactional(readOnly = true)
    public CustomerResponse get(
            Long id,
            Long uid,
            boolean staff) {

        Customer c = customers.findById(id)
                .orElseThrow(this::notFound);

        if (!staff && !c.userId.equals(uid)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Not your customer profile");
        }

        return dto(c);
    }

    // UPDATE CUSTOMER
    @Override
    @Transactional
    public CustomerResponse update(
            Long uid,
            UpdateCustomerRequest r) {

        Customer c = own(uid);

        c.firstName = r.firstName();
        c.middleName = r.middleName();
        c.lastName = r.lastName();
        c.alternatePhone = r.alternatePhone();
        c.occupation = r.occupation();
        c.employmentStatus = r.employmentStatus();
        c.annualIncomeBand = r.annualIncomeBand();

        customers.flush();

        return dto(c);
    }

    // ADD ADDRESS
    @Override
    @Transactional
    public AddressResponse addAddress(
            Long uid,
            AddressRequest r) {

        Customer c = own(uid);

        if (r.primaryAddress()) {
            c.addresses.forEach(
                    a -> a.primaryAddress = false);
        }

        c.addAddress(address(r));

        customers.flush();

        return addressDto(c.addresses.getLast());
    }

    // DELETE ADDRESS
    @Override
    @Transactional
    public void deleteAddress(
            Long uid,
            Long id) {

        Customer c = own(uid);

        CustomerAddress a = c.addresses.stream()
                .filter(x -> x.id.equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "Address not found"));

        if (c.addresses.size() == 1) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Cannot remove last address");
        }

        if (a.primaryAddress) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Assign another primary address first");
        }

        c.addresses.remove(a);

        customers.flush();
    }

    // ADD NOMINEE
    @Override
    @Transactional
    public NomineeResponse addNominee(
            Long uid,
            NomineeRequest r) {

        Customer c = own(uid);

        int total = c.nominees.stream()
                .mapToInt(n -> n.sharePercentage)
                .sum() + r.sharePercentage();

        if (total > 100) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Nominee shares exceed 100");
        }

        c.addNominee(nominee(r));

        customers.flush();

        return nomineeDto(c.nominees.getLast());
    }

    // DELETE NOMINEE
    @Override
    @Transactional
    public void deleteNominee(
            Long uid,
            Long id) {

        Customer c = own(uid);

        if (!c.nominees.removeIf(
                n -> n.id.equals(id))) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Nominee not found");
        }

        customers.flush();
    }

    // LIST CUSTOMERS
    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(
            Pageable pageable) {

        return customers.findAll(pageable)
                .map(this::dto);
    }

    // CHANGE CUSTOMER STATUS
    @Override
    @Transactional
    public CustomerResponse changeStatus(
            Long id,
            StatusRequest r) {

        Customer c = customers.findById(id)
                .orElseThrow(this::notFound);

        if (!Set.of(
                "SUSPENDED",
                "CLOSED",
                "PENDING_KYC"
        ).contains(r.status())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Status transition requires trusted KYC workflow");
        }

        c.status = r.status();

        customers.flush();

        return dto(c);
    }

    // ACTIVATE CUSTOMER USING JWT-BASED KYC VERIFICATION
    @Transactional
    public CustomerResponse activate(
            Long customerId,
            ActivationRequest request,
            String customerBearer) {

        Customer customer = customers.findById(customerId)
                .orElseThrow(this::notFound);

        if (!"PENDING_KYC".equals(customer.status)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Customer is not awaiting KYC activation");
        }

        // Verify customer identity through Auth Service
        var identity = authClient.me(customerBearer);

        if (identity == null
                || identity.userId() == null
                || identity.email() == null
                || !identity.userId().equals(customer.userId)
                || !identity.email().equalsIgnoreCase(
                        customer.email)) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Customer identity mismatch");
        }

        // Verify KYC using the customer's JWT
        var eligibility =
                kycClient.eligibility(customerBearer);

        if (eligibility == null
                || eligibility.customerId() == null
                || !identity.email().equalsIgnoreCase(
                        eligibility.customerId())) {

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "KYC verification unavailable");
        }

        if (!eligibility.approved()) {
            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Customer KYC is not approved");
        }

        customer.riskLevel = request.riskLevel();
        customer.status = "ACTIVE";
        customer.kycLastVerifiedAt = Instant.now();

        customers.flush();

        return dto(customer);
    }
}