package com.nova.banking.account.repository;
import com.nova.banking.account.entity.Account;import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.domain.*;
public interface AccountRepository extends JpaRepository<Account,Long> {Page<Account> findByCustomerId(Long id,Pageable page);long countByCustomerId(Long id);}
