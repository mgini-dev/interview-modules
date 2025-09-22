package com.example.cbs_project.queue.producer;

import com.example.cbs_project.entity.Customer;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerMessageProducer {
    @Autowired
    private AmqpTemplate amqpTemplate;
    
    @Value("${rabbitmq.exchange}")
    private String exchange;
    
    @Value("${rabbitmq.routingkey.customer}")
    private String routingKey;
    
    public void sendMessage(List<Customer> customers) {
        amqpTemplate.convertAndSend(exchange, routingKey, customers);
    }
}