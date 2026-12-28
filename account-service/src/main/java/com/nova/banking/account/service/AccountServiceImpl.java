package com.nova.banking.account.service;

import com.nova.banking.account.client.*;
import com.nova.banking.account.dto.AccountDtos.*;
import com.nova.banking.account.entity.*;
import com.nova.banking.account.exception.*;
import com.nova.banking.account.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;

import java.util.*;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accounts;
    private final AccountStatusHistoryRepository changes;
    private final CustomerClient customers;
    private final KycClient kyc;
    private final AuthClient authClient;
    private final String kycInternalSecret;

    public AccountServiceImpl(
            AccountRepository a,
            AccountStatusHistoryRepository h,
            CustomerClient c,
            KycClient k,
            AuthClient authClient,
            @Value("${app.kyc.internal-secret}") String kycInternalSecret) {

        this.accounts = a;
        this.changes = h;
        this.customers = c;
        this.kyc = k;
        this.authClient = authClient;
        this.kycInternalSecret = kycInternalSecret;
    }

    private ApiException error(
            HttpStatus status,
            String code,
            String message) {

        return new ApiException(status, code, message);
    }

    // Verify customer identity through Customer Service
    private CustomerClient.CustomerProfile customer(
            Long uid,
            String bearer) {

        var c = customers.me(bearer);

        if (c == null) {
            throw error(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "CUSTOMER_UNAVAILABLE",
                    "Customer Service unavailable or verification failed");
        }

        if (c.id() == null
                || c.userId() == null
                || !uid.equals(c.userId())) {

            throw error(
                    HttpStatus.FORBIDDEN,
                    "CUSTOMER_MISMATCH",
                    "Customer identity mismatch");
        }

        return c;
    }

    // Verify account ownership
    private Account owned(
            Long uid,
            String bearer,
            Long id) {

        var c = customer(uid, bearer);

        Account a = accounts.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "ACCOUNT_NOT_FOUND",
                        "Account not found"));

        if (!a.customerId.equals(c.id())) {
            throw error(
                    HttpStatus.NOT_FOUND,
                    "ACCOUNT_NOT_FOUND",
                    "Account not found");
        }

        return a;
    }

    // Convert entity to response DTO
    private AccountResponse response(Account a) {

        return new AccountResponse(
                a.id,
                a.customerId,
                a.accountNumber,
                a.accountType,
                a.branchCode,
                a.currency,
                a.status,
                a.openedAt,
                a.nominees.stream()
                        .map(n -> new NomineeResponse(
                                n.id,
                                n.fullName,
                                n.relationship,
                                n.dateOfBirth,
                                n.contactNumber,
                                n.sharePercentage))
                        .toList()
        );
    }

    // OPEN ACCOUNT
    @Override
    @Transactional
    public AccountResponse open(
            Long uid,
            String bearer,
            OpenAccountRequest req) {

        // Step 1: Verify customer
        var c = customer(uid, bearer);

        // Step 2: Customer must be ACTIVE
        if (!"ACTIVE".equals(c.status())) {
            throw error(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "CUSTOMER_INACTIVE",
                    "Customer must be ACTIVE before opening an account");
        }

        // Step 3: Risk validation
        if (!Set.of("LOW", "MEDIUM").contains(c.riskLevel())) {
            throw error(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "RISK_REVIEW_REQUIRED",
                    "Customer risk review is required");
        }

        // Step 4: Resolve authenticated identity
        var identity = authClient.me(bearer);

        if (identity == null
                || identity.userId() == null
                || identity.email() == null
                || !uid.equals(identity.userId())) {

            throw error(
                    HttpStatus.UNAUTHORIZED,
                    "IDENTITY_MISMATCH",
                    "Unable to verify customer identity");
        }

        // Step 5: Check KYC eligibility
        KycClient.EligibilityResponse k = kyc.eligibility(
                identity.email(),
                kycInternalSecret);

        if (k == null
                || k.customerId() == null
                || !identity.email().equalsIgnoreCase(k.customerId())) {

            throw error(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "KYC_UNAVAILABLE",
                    "KYC eligibility could not be verified");
        }

        if (!k.approved()) {
            throw error(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "KYC_NOT_APPROVED",
                    "KYC is not approved");
        }

        // Step 6: Validate nominees
        List<NomineeRequest> nominees =
                req.nominees() == null
                        ? List.of()
                        : req.nominees();

        if (nominees.size() > 5) {
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "NOMINEE_LIMIT",
                    "Maximum five nominees");
        }

        if (!nominees.isEmpty()
                && nominees.stream()
                        .mapToInt(NomineeRequest::sharePercentage)
                        .sum() != 100) {

            throw error(
                    HttpStatus.BAD_REQUEST,
                    "NOMINEE_SHARES",
                    "Nominee shares must total 100");
        }

        // Step 7: Create account
        Account a = new Account();

        a.customerId = c.id();
        a.accountNumber = "A"
                + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 19)
                        .toUpperCase();

        a.accountType = req.accountType();
        a.branchCode = req.branchCode();
        a.currency = req.currency();

        // Step 8: Save nominees
        for (var r : nominees) {

            AccountNominee n = new AccountNominee();

            n.fullName = r.fullName();
            n.relationship = r.relationship();
            n.dateOfBirth = r.dateOfBirth();
            n.contactNumber = r.contactNumber();
            n.sharePercentage = r.sharePercentage();

            a.addNominee(n);
        }

        accounts.saveAndFlush(a);

        // Step 9: Record account status history
        AccountStatusHistory h = new AccountStatusHistory();

        h.account = a;
        h.oldStatus = "NEW";
        h.newStatus = "ACTIVE";
        h.actorUserId = uid;
        h.reason =
                "Account opened after customer and KYC verification";

        changes.save(h);

        return response(a);
    }

    // GET MY ACCOUNTS
    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> mine(
            Long uid,
            String bearer,
            int page,
            int size) {

        var c = customer(uid, bearer);

        return accounts.findByCustomerId(
                c.id(),
                PageRequest.of(
                        Math.max(0, page),
                        Math.min(100, Math.max(1, size)),
                        Sort.by("id").descending()))
                .map(this::response);
    }

    // GET ACCOUNT BY ID
    @Override
    @Transactional(readOnly = true)
    public AccountResponse get(
            Long uid,
            String bearer,
            Long id) {

        return response(owned(uid, bearer, id));
    }

    // FREEZE ACCOUNT
    @Override
    @Transactional
    public AccountResponse freeze(
            Long uid,
            String bearer,
            Long id,
            StatusRequest req) {

        Account a = owned(uid, bearer, id);

        if (!"ACTIVE".equals(a.status)) {
            throw error(
                    HttpStatus.CONFLICT,
                    "INVALID_STATUS",
                    "Only ACTIVE accounts may be frozen");
        }

        a.status = "FROZEN";

        AccountStatusHistory h = new AccountStatusHistory();

        h.account = a;
        h.oldStatus = "ACTIVE";
        h.newStatus = "FROZEN";
        h.actorUserId = uid;
        h.reason = req.reason();

        changes.save(h);

        return response(a);
    }

    // ACCOUNT STATUS HISTORY
    @Override
    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> history(
            Long uid,
            String bearer,
            Long id) {

        owned(uid, bearer, id);

        return changes.findByAccount_IdOrderByChangedAtDesc(id)
                .stream()
                .map(h -> new StatusHistoryResponse(
                        h.oldStatus,
                        h.newStatus,
                        h.actorUserId,
                        h.changedAt,
                        h.reason))
                .toList();
    }

    // CUSTOMER ACCOUNT SUMMARY
    @Override
    @Transactional(readOnly = true)
    public AccountSummary summary(
            Long uid,
            String bearer,
            Long customerId) {

        var c = customer(uid, bearer);

        if (!c.id().equals(customerId)) {
            throw error(
                    HttpStatus.FORBIDDEN,
                    "CUSTOMER_MISMATCH",
                    "Cannot view another customer's accounts");
        }

        return new AccountSummary(
                customerId,
                accounts.countByCustomerId(customerId),
                true,
                null);
    }
}