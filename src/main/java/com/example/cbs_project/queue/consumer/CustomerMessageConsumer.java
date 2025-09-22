package com.example.cbs_project.queue.consumer;


import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.service.CustomerService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerMessageConsumer {
    @Autowired
    private CustomerService customerService;
    
    @RabbitListener(queues = "${rabbitmq.queue.customer}")
    public void receiveMessage(List<Customer> customers) {
        try {
            customerService.bulkCreateCustomers(customers);
        } catch (Exception e) {
            System.err.println("Error processing bulk customer upload: " + e.getMessage());
        }
    }
}