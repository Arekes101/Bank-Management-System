package com.bank.account.service;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateBalanceRequest;
import com.bank.account.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);

    AccountResponse updateBalance(Long id, UpdateBalanceRequest request);

    AccountResponse getAccountById(Long id);

    List<AccountResponse> getAllAccounts();

    List<AccountResponse> getAccountsByCustomerId(Long customerId);

    void deleteAccount(Long id);

}