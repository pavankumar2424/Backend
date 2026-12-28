package com.nova.banking.account.entity;
import jakarta.persistence.*;import java.time.LocalDate;
@Entity @Table(name="account_nominees") public class AccountNominee {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="account_id",nullable=false) public Account account;
@Column(nullable=false) public String fullName;
@Column(nullable=false) public String relationship;
@Column(nullable=false) public LocalDate dateOfBirth;
@Column(nullable=false) public String contactNumber;
@Column(nullable=false) public Integer sharePercentage;
}
