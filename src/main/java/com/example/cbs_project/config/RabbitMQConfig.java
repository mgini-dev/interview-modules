package com.example.cbs_project.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    @Value("${rabbitmq.queue.customer}")
    private String customerQueue;
    
    @Value("${rabbitmq.queue.transaction}")
    private String transactionQueue;
    
    @Value("${rabbitmq.exchange}")
    private String exchange;
    
    @Value("${rabbitmq.routingkey.customer}")
    private String customerRoutingKey;
    
    @Value("${rabbitmq.routingkey.transaction}")
    private String transactionRoutingKey;
    
    @Bean
    Queue customerQueue() {
        return new Queue(customerQueue, true);
    }
    
    @Bean
    Queue transactionQueue() {
        return new Queue(transactionQueue, true);
    }
    
    @Bean
    DirectExchange exchange() {
        return new DirectExchange(exchange);
    }
    
    @Bean
    Binding bindingCustomer(Queue customerQueue, DirectExchange exchange) {
        return BindingBuilder.bind(customerQueue).to(exchange).with(customerRoutingKey);
    }
    
    @Bean
    Binding bindingTransaction(Queue transactionQueue, DirectExchange exchange) {
        return BindingBuilder.bind(transactionQueue).to(exchange).with(transactionRoutingKey);
    }
    
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}