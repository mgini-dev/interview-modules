package com.example.cbs_project.queue.producer;

import com.example.cbs_project.dto.TransactionMessageDTO;
import com.example.cbs_project.entity.Transaction;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TransactionMessageProducer {

    @Autowired
    private AmqpTemplate amqpTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.routingkey.transaction}")
    private String routingKey;

    public void sendMessage(Transaction transaction) {
        // Convert Transaction entity to DTO
        TransactionMessageDTO dto = new TransactionMessageDTO(
                transaction.getAccountFrom().getAccountNumber(),
                transaction.getAccountTo().getAccountNumber(),
                transaction.getAmount(),
                transaction.getType().name()
        );

        amqpTemplate.convertAndSend(exchange, routingKey, dto);
    }
}
