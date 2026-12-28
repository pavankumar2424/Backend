package com.bank.beneficiery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.beneficiery.entity.BeneficiaryVerificationHistoryEntity;

@Repository
public interface BeneficiaryVerificationHistoryRepository
        extends JpaRepository<BeneficiaryVerificationHistoryEntity, String> {

    List<BeneficiaryVerificationHistoryEntity>
        findByBeneficiaryIdOrderByVerifiedAtDesc(String beneficiaryId);
}