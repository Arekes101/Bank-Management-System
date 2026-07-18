package com.bank.account.mapper;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.entity.Account;

public class AccountMapper {

    public static Account toEntity(CreateAccountRequest request) {

        Account account = new Account();

        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getBalance());   // <-- Added

        return account;
    }

    public static AccountResponse toResponse(Account account) {

        AccountResponse response = new AccountResponse();

        response.setAccountId(account.getAccountId());
        response.setCustomerId(account.getCustomerId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCreatedAt(account.getCreatedAt());

        return response;
    }
}