package com.nova.banking.account.entity;
import jakarta.persistence.*;import java.time.*;import java.util.*;
@Entity @Table(name="accounts",indexes=@Index(name="idx_account_customer",columnList="customer_id")) public class Account {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Version public Long version;
@Column(name="customer_id",nullable=false) public Long customerId;
@Column(nullable=false,unique=true,length=25) public String accountNumber;
@Column(nullable=false,length=20) public String accountType;
@Column(nullable=false,length=3) public String currency="INR";
@Column(nullable=false,length=20) public String branchCode;
@Column(nullable=false,length=20) public String status="ACTIVE";
@Column(nullable=false) public Instant openedAt;
@OneToMany(mappedBy="account",cascade=CascadeType.ALL,orphanRemoval=true) public List<AccountNominee> nominees=new ArrayList<>();
@PrePersist void created(){openedAt=Instant.now();}
public void addNominee(AccountNominee n){n.account=this;nominees.add(n);}
}
