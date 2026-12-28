package bank.kyc.repository;

import bank.kyc.entity.KycRecord;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KycRepository extends JpaRepository<KycRecord, String> {
    List<KycRecord> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    boolean existsByCustomerIdAndStatus(String customerId, KycRecord.Status status);
    Page<KycRecord> findByStatusAndReviewerIdIsNull(KycRecord.Status status, Pageable pageable);
    Page<KycRecord> findByStatusAndReviewerId(KycRecord.Status status, String reviewerId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from KycRecord k where k.id = :id")
    Optional<KycRecord> lockById(@Param("id") String id);
}