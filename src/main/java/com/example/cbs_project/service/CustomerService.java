package com.example.cbs_project.service;


import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.repository.CustomerRepository;
import com.example.cbs_project.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new RuntimeException("Customer with email already exists: " + customer.getEmail());
        }
        
        if (customer.getPhoneNumber() != null && 
            customerRepository.existsByPhoneNumber(customer.getPhoneNumber())) {
            throw new RuntimeException("Customer with phone number already exists: " + customer.getPhoneNumber());
        }
        
        return customerRepository.save(customer);
    }
    
    public List<Customer> bulkCreateCustomers(List<Customer> customers) {
        List<Customer> savedCustomers = new java.util.ArrayList<>();
        for (Customer customer : customers) {
            try {
                if (!customerRepository.existsByEmail(customer.getEmail())) {
                    savedCustomers.add(customerRepository.save(customer));
                }
            } catch (Exception e) {
                // Log error but continue processing other records
                System.err.println("Error creating customer: " + e.getMessage());
            }
        }
        return savedCustomers;
    }
    
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = getCustomerById(id);
        
        if (customerDetails.getFirstName() != null) {
            customer.setFirstName(customerDetails.getFirstName());
        }
        
        if (customerDetails.getLastName() != null) {
            customer.setLastName(customerDetails.getLastName());
        }
        
        if (customerDetails.getEmail() != null && 
            !customerDetails.getEmail().equals(customer.getEmail())) {
            if (customerRepository.existsByEmail(customerDetails.getEmail())) {
                throw new RuntimeException("Email already exists: " + customerDetails.getEmail());
            }
            customer.setEmail(customerDetails.getEmail());
        }
        
        if (customerDetails.getPhoneNumber() != null && 
            !customerDetails.getPhoneNumber().equals(customer.getPhoneNumber())) {
            if (customerRepository.existsByPhoneNumber(customerDetails.getPhoneNumber())) {
                throw new RuntimeException("Phone number already exists: " + customerDetails.getPhoneNumber());
            }
            customer.setPhoneNumber(customerDetails.getPhoneNumber());
        }
        
        return customerRepository.save(customer);
    }
    
    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        
        // Check if customer has accounts
        List<com.example.cbs_project.entity.Account> accounts = accountRepository.findByCustomerId(id);
        if (!accounts.isEmpty()) {
            throw new RuntimeException("Cannot delete customer with existing accounts");
        }
        
        customerRepository.delete(customer);
    }
}