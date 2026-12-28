package com.example.banking.customer.client;
public record KycStatus(Long customerId,String status,boolean available,String reason) {
 public static KycStatus unavailable(Long id){return new KycStatus(id,"UNKNOWN",false,"KYC service unavailable");}
}
