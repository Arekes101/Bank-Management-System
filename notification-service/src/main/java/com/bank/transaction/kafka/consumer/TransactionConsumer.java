package com.bank.transaction.kafka.consumer;

import com.bank.transaction.kafka.dto.TransactionEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TransactionConsumer {

    @KafkaListener(
            topics = "transaction-events",
            groupId = "notification-group"
    )
    public void consume(TransactionEvent event) {

        System.out.println("\n========================================");
        System.out.println("NEW TRANSACTION RECEIVED");
        System.out.println("Transaction ID : " + event.getTransactionId());
        System.out.println("Type           : " + event.getTransactionType());
        System.out.println("Amount         : ₹" + event.getAmount());
        System.out.println("From Account   : " + event.getFromAccountId());
        System.out.println("To Account     : " + event.getToAccountId());
        System.out.println("Status         : " + event.getStatus());
        System.out.println("Time           : " + event.getTransactionTime());
        System.out.println("========================================\n");
    }
}