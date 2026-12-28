package com.nova.banking.account.repository;
import com.nova.banking.account.entity.AccountStatusHistory;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface AccountStatusHistoryRepository extends JpaRepository<AccountStatusHistory,Long> {List<AccountStatusHistory> findByAccount_IdOrderByChangedAtDesc(Long id);}
