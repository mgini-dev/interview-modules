package com.example.cbs_project.controller;


import com.example.cbs_project.dto.CustomerDTO;
import com.example.cbs_project.dto.BulkUploadResponse;
import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.service.CustomerService;
import com.example.cbs_project.queue.producer.CustomerMessageProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

 import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private CustomerMessageProducer customerMessageProducer;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerDTO> createCustomer(@RequestBody Customer customer) {
        Customer createdCustomer = customerService.createCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(CustomerDTO.fromEntity(createdCustomer));
    }
    
@PostMapping("/bulk-csv")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<BulkUploadResponse> bulkUploadCsv(@RequestParam("file") MultipartFile file) throws IOException {
    if (file.isEmpty()) {
        return ResponseEntity.badRequest().body(
            new BulkUploadResponse("File is empty", 0, 0, Collections.emptyList())
        );
    }

    List<Customer> customers = new ArrayList<>();
    List<String> errors = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
        // Parse CSV with headers: firstName,lastName,email,phoneNumber
        CSVParser parser = CSVFormat.DEFAULT
            .withFirstRecordAsHeader()
            .withIgnoreHeaderCase()
            .withTrim()
            .parse(reader);

        for (CSVRecord record : parser) {
            try {
                Customer c = new Customer();
                c.setFirstName(record.get("firstName"));
                c.setLastName(record.get("lastName"));
                c.setEmail(record.get("email"));
                c.setPhoneNumber(record.get("phoneNumber"));
                customers.add(c);
            } catch (Exception e) {
                errors.add("Row " + record.getRecordNumber() + ": " + e.getMessage());
            }
        }
    }

    if (!customers.isEmpty()) {
        // Send valid customers to RabbitMQ for async processing
        customerMessageProducer.sendMessage(customers);
    }

    BulkUploadResponse response = new BulkUploadResponse(
        "CSV bulk upload initiated. Valid rows sent for processing.",
        customers.size() + errors.size(),
        errors.size(),
        errors
    );

    return ResponseEntity.accepted().body(response);
}

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(CustomerDTO.fromEntity(customer));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        List<CustomerDTO> customerDTOs = customers.stream()
            .map(CustomerDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(customerDTOs);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        Customer updatedCustomer = customerService.updateCustomer(id, customerDetails);
        return ResponseEntity.ok(CustomerDTO.fromEntity(updatedCustomer));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}