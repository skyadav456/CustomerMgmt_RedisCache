package com.sharad.customermgmt_rediscache.repository;


import com.sharad.customermgmt_rediscache.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer,Long> {
}
