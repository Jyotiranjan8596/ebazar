package com.pos.multivendor_pos.repository;

import com.pos.multivendor_pos.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer,Integer> {
}