package com.example.banking.customer.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "customer_nominees")
public class CustomerNominee {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	public Customer customer;
	@Column(nullable = false)
	public String fullName;
	@Column(nullable = false)
	public String relationship;
	@Column(nullable = false)
	public LocalDate dateOfBirth;
	@Column(nullable = false)
	public String contactNumber;
	@Column(nullable = false)
	public Integer sharePercentage;
}
