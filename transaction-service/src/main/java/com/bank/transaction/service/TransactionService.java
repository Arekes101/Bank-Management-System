package com.bank.transaction.service;

import com.bank.transaction.dto.request.TransactionRequest;
import com.bank.transaction.dto.response.TransactionResponse;

import java.util.List;

public interface TransactionService {

    TransactionResponse createTransaction(TransactionRequest request);

    TransactionResponse getTransactionById(Long id);

    List<TransactionResponse> getAllTransactions();

    List<TransactionResponse> getTransactionsByAccountId(Long accountId);

}