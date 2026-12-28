package bank.kyc.repository;

import bank.kyc.entity.KycHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KycHistoryRepository extends JpaRepository<KycHistory, String> {}