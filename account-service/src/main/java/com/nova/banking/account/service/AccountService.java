package com.nova.banking.account.service;
import com.nova.banking.account.dto.AccountDtos.*;import org.springframework.data.domain.Page;import java.util.*;
public interface AccountService {
AccountResponse open(Long userId,String bearer,OpenAccountRequest request);
Page<AccountResponse> mine(Long userId,String bearer,int page,int size);
AccountResponse get(Long userId,String bearer,Long id);
AccountResponse freeze(Long userId,String bearer,Long id,StatusRequest request);
List<StatusHistoryResponse> history(Long userId,String bearer,Long id);
AccountSummary summary(Long userId,String bearer,Long customerId);
}
