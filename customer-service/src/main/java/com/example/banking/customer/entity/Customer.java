package com.example.banking.customer.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "customers", uniqueConstraints = { @UniqueConstraint(columnNames = "user_id"),
		@UniqueConstraint(columnNames = "customer_number") })
public class Customer {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	@Column(name = "user_id", nullable = false, updatable = false)
	public Long userId;
	@Column(name = "customer_number", nullable = false, updatable = false)
	public String customerNumber;
	@Column(nullable = false)
	public String firstName;
	public String middleName;
	@Column(nullable = false)
	public String lastName;
	@Column(nullable = false)
	public LocalDate dateOfBirth;
	public String gender;
	@Column(nullable = false)
	public String email;
	@Column(nullable = false)
	public String mobileNumber;
	public String alternatePhone;
	public String nationality;
	public String occupation;
	public String employmentStatus;
	public String annualIncomeBand;
	@Column(nullable = false)
	public String status = "PENDING_KYC";
	@Column(nullable = false)
	public String riskLevel = "UNASSESSED";
	public Instant kycLastVerifiedAt;
	public Instant createdAt;
	public Instant updatedAt;
	@Version
	public Long version;
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	public List<CustomerAddress> addresses = new ArrayList<>();
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	public List<CustomerNominee> nominees = new ArrayList<>();

	@PrePersist
	void created() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void updated() {
		updatedAt = Instant.now();
	}

	public void addAddress(CustomerAddress a) {
		a.customer = this;
		addresses.add(a);
	}

	public void addNominee(CustomerNominee n) {
		n.customer = this;
		nominees.add(n);
	}
}
