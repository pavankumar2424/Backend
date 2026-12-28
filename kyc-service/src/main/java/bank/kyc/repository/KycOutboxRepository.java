package bank.kyc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.entity.KycOutboxEvent.OutboxStatus;

@Repository
public interface KycOutboxRepository
        extends JpaRepository<KycOutboxEvent, String> {

    List<KycOutboxEvent> findTop20ByStatusOrderByCreatedAtAsc(
            OutboxStatus status);
}