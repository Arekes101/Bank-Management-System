package com.bank.transaction.client;

import com.bank.transaction.client.dto.AccountResponse;
import com.bank.transaction.client.dto.UpdateBalanceRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class AccountServiceClient {

    @Autowired
    private RestTemplate restTemplate;

    private static final String ACCOUNT_SERVICE_URL =
            "http://localhost:8082/api/v1/accounts/";

    public AccountResponse getAccountById(Long accountId) {

        return restTemplate.getForObject(
                ACCOUNT_SERVICE_URL + accountId,
                AccountResponse.class
        );

    }

    public void updateBalance(Long accountId, UpdateBalanceRequest request) {

        restTemplate.put(
                ACCOUNT_SERVICE_URL + accountId + "/balance",
                request
        );

    }
}