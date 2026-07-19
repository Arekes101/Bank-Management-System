package com.bank.transaction.service.impl;

import com.bank.transaction.client.AccountServiceClient;
import com.bank.transaction.client.dto.AccountResponse;
import com.bank.transaction.client.dto.UpdateBalanceRequest;
import com.bank.transaction.dto.request.TransactionRequest;
import com.bank.transaction.dto.response.TransactionResponse;
import com.bank.transaction.entity.Transaction;
import com.bank.transaction.enums.TransactionStatus;
import com.bank.transaction.enums.TransactionType;
import com.bank.transaction.exception.InsufficientBalanceException;
import com.bank.transaction.exception.ResourceNotFoundException;
import com.bank.transaction.kafka.dto.TransactionEvent;
import com.bank.transaction.kafka.producer.TransactionProducer;
import com.bank.transaction.mapper.TransactionMapper;
import com.bank.transaction.repository.TransactionRepository;
import com.bank.transaction.service.TransactionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final TransactionMapper transactionMapper;
    private final TransactionProducer transactionProducer;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountServiceClient accountServiceClient,
                                  TransactionMapper transactionMapper,
                                  TransactionProducer transactionProducer) {
        this.transactionRepository = transactionRepository;
        this.accountServiceClient = accountServiceClient;
        this.transactionMapper = transactionMapper;
        this.transactionProducer = transactionProducer;
    }

    @Override
    public TransactionResponse createTransaction(TransactionRequest request) {

        Transaction transaction = new Transaction();

        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setStatus(TransactionStatus.SUCCESS);

        if (request.getTransactionType() == TransactionType.DEPOSIT) {

            AccountResponse account =
                    accountServiceClient.getAccountById(request.getToAccountId());

            UpdateBalanceRequest update = new UpdateBalanceRequest();
            update.setBalance(account.getBalance().add(request.getAmount()));

            accountServiceClient.updateBalance(account.getAccountId(), update);

            transaction.setToAccountId(account.getAccountId());

        } else if (request.getTransactionType() == TransactionType.WITHDRAW) {

            AccountResponse account =
                    accountServiceClient.getAccountById(request.getFromAccountId());

            if (account.getBalance().compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient Balance");
            }

            UpdateBalanceRequest update = new UpdateBalanceRequest();
            update.setBalance(account.getBalance().subtract(request.getAmount()));

            accountServiceClient.updateBalance(account.getAccountId(), update);

            transaction.setFromAccountId(account.getAccountId());

        } else {

            AccountResponse from =
                    accountServiceClient.getAccountById(request.getFromAccountId());

            AccountResponse to =
                    accountServiceClient.getAccountById(request.getToAccountId());

            if (from.getBalance().compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient Balance");
            }

            UpdateBalanceRequest fromUpdate = new UpdateBalanceRequest();
            fromUpdate.setBalance(from.getBalance().subtract(request.getAmount()));

            accountServiceClient.updateBalance(from.getAccountId(), fromUpdate);

            UpdateBalanceRequest toUpdate = new UpdateBalanceRequest();
            toUpdate.setBalance(to.getBalance().add(request.getAmount()));

            accountServiceClient.updateBalance(to.getAccountId(), toUpdate);

            transaction.setFromAccountId(from.getAccountId());
            transaction.setToAccountId(to.getAccountId());
        }

        transaction = transactionRepository.save(transaction);

        TransactionEvent event = new TransactionEvent(
                transaction.getTransactionId(),
                transaction.getFromAccountId(),
                transaction.getToAccountId(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getTransactionTime()
        );

        transactionProducer.sendTransactionEvent(event);

        return transactionMapper.toResponse(transaction);
    }

    @Override
    public TransactionResponse getTransactionById(Long id) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transaction not found"));

        return transactionMapper.toResponse(transaction);
    }

    @Override
    public List<TransactionResponse> getAllTransactions() {

        return transactionRepository.findAll()
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {

        List<TransactionResponse> transactions = new java.util.ArrayList<>();

        transactions.addAll(
                transactionRepository.findByFromAccountId(accountId)
                        .stream()
                        .map(transactionMapper::toResponse)
                        .toList());

        transactions.addAll(
                transactionRepository.findByToAccountId(accountId)
                        .stream()
                        .map(transactionMapper::toResponse)
                        .toList());

        return transactions;
    }
}