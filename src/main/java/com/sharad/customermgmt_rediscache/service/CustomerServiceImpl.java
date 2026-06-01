package com.sharad.customermgmt_rediscache.service;

import com.sharad.customermgmt_rediscache.entity.Customer;
import com.sharad.customermgmt_rediscache.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    @Autowired
   private CustomerRepository repository;

    @Override
    @Cacheable(
            value="customer",
            key = "'customer:' + #id",
            //unless= "#result==null",
            sync = true)
    public Customer getCustomer(Long id) {
        log.info("Fetching customer by id {}", id);
        //simulateSlowDB();
        return repository.findById(id).orElseThrow(
                        () -> new RuntimeException("Customer Not Found"));
    }

    @Override
    @CachePut(
            value="customer",
            key="'customer:' +#customer.customerId"
    )
    public Customer updateCustomer(Customer customer) {
        log.info("Updating customer {}", customer);
        return repository.save(customer);
    }

    @Override
    @CacheEvict(value = "customer",
            key = "'customer:' + #id"
    )
    public void deleCustomerById(Long customerId) {
        log.info("Deleting customer by id {}", customerId);
        Customer customer=repository.findById(customerId).orElseThrow(()->
                new RuntimeException("customer Not Found"));
        repository.delete(customer);
        log.info("Deleted Customer {}", customer);
        return ;
    }

    @Override
    public Customer createCustomer(Customer customer) {
        return repository.save(customer);
    }

    @Override
    public List<Customer> getAllCustomers() {
        log.info("Fetching all customers");
        List<Customer> customer=repository.findAll();
        log.info("Fetched all customers ");
        return customer;
    }


    private void simulateSlowDB() {
        try {
            Thread.sleep(5000);
        }
        catch(Exception ignored){}
    }
}
