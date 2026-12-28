package com.nova.banking.account.entity;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="account_status_history") public class AccountStatusHistory {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="account_id",nullable=false) public Account account;
@Column(nullable=false) public String oldStatus;
@Column(nullable=false) public String newStatus;
@Column(nullable=false) public Long actorUserId;
@Column(nullable=false) public Instant changedAt=Instant.now();
@Column(nullable=false) public String reason;
}
