package com.bank.transactions.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.transactions.entity.IdempotencyEntity;

@Repository
public interface IdempotencyRepository
        extends JpaRepository<IdempotencyEntity, Long> {

    Optional<IdempotencyEntity> findByCustomerIdAndIdempotencyKey(
            String customerId,
            String idempotencyKey
    );

    boolean existsByCustomerIdAndIdempotencyKey(
            String customerId,
            String idempotencyKey
    );
}