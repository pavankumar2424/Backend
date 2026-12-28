package com.bank.beneficiery.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.beneficiery.entity.BeneficiaryEntity;
import com.bank.beneficiery.enums.BeneficiaryStatus;


@Repository
public interface BeneficiaryRepository
        extends JpaRepository<BeneficiaryEntity, String> {

    // Get all beneficiaries belonging to a customer
    List<BeneficiaryEntity> findByCustomerId(
            String customerId);

    // Get a specific beneficiary belonging to a customer
    Optional<BeneficiaryEntity> findByBeneficiaryIdAndCustomerId(
            String beneficiaryId,
            String customerId);

    // Get beneficiaries by verification status
    List<BeneficiaryEntity> findByCustomerIdAndStatus(
            String customerId,
            BeneficiaryStatus status);

    // Check whether the customer already has this beneficiary
    boolean existsByCustomerIdAndAccountNumberAndIfscCodeAndStatusNot(
            String customerId,
            String accountNumber,
            String ifscCode,
            BeneficiaryStatus status);
}