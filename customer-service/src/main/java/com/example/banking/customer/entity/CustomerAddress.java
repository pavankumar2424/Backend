package com.example.banking.customer.entity;
import jakarta.persistence.*;
@Entity @Table(name="customer_addresses") public class CustomerAddress {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id",nullable=false) public Customer customer;
 @Column(nullable=false) public String type; @Column(nullable=false) public String line1; public String line2;
 @Column(nullable=false) public String city; @Column(nullable=false) public String state; @Column(nullable=false) public String postalCode;
 @Column(nullable=false) public String country="IN"; @Column(nullable=false) public boolean primaryAddress;
}
