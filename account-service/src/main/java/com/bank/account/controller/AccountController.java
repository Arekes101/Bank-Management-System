package com.bank.account.controller;

import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateBalanceRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public AccountResponse createAccount(
            @Valid @RequestBody CreateAccountRequest request){

        return accountService.createAccount(request);
    }

    @GetMapping("/{id}")
    public AccountResponse getAccountById(
            @PathVariable Long id){

        return accountService.getAccountById(id);
    }

    @GetMapping
    public List<AccountResponse> getAllAccounts(){

        return accountService.getAllAccounts();
    }

    @GetMapping("/customer/{customerId}")
    public List<AccountResponse> getCustomerAccounts(
            @PathVariable Long customerId){

        return accountService.getAccountsByCustomerId(customerId);
    }

    @PutMapping("/{id}/balance")
    public AccountResponse updateBalance(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBalanceRequest request) {

        return accountService.updateBalance(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteAccount(
            @PathVariable Long id){

        accountService.deleteAccount(id);
    }
}