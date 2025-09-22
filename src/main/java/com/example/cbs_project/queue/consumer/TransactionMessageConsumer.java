package com.example.cbs_project.queue.consumer;

import com.example.cbs_project.entity.Transaction;
import com.example.cbs_project.service.TransactionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TransactionMessageConsumer {
    @Autowired
    private TransactionService transactionService;
    
    @RabbitListener(queues = "${rabbitmq.queue.transaction}")
    public void receiveMessage(Transaction transaction) {
        try {
            // For demo purposes, auto-approve all transactions
            // In a real system, this would require proper approval workflow
            transactionService.processTransaction(transaction.getId(), "admin");
        } catch (Exception e) {
            System.err.println("Error processing transaction: " + e.getMessage());
        }
    }
}