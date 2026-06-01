package com.sharad.customermgmt_rediscache.service;

import com.sharad.customermgmt_rediscache.entity.Customer;

import java.util.List;

public interface CustomerService {

    public Customer getCustomer(Long id);
    Customer updateCustomer(Customer customer);
    void deleCustomerById(Long customerId);
    Customer createCustomer(Customer customer);
    List<Customer> getAllCustomers();
}
