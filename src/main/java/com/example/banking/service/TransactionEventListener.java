package com.example.banking.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventListener {
    @KafkaListener(topics = "bank-transactions", groupId = "banking-demo")
    public void receive(String event) {
        System.out.println("Kafka received banking event: " + event);
    }
}
