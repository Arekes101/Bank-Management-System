package com.bank.account.service.impl;

import com.bank.account.client.CustomerServiceClient;
import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.request.UpdateBalanceRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.entity.Account;
import com.bank.account.exception.DuplicateResourceException;
import com.bank.account.exception.ResourceNotFoundException;
import com.bank.account.mapper.AccountMapper;
import com.bank.account.repository.AccountRepository;
import com.bank.account.service.AccountService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerServiceClient customerServiceClient;

    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerServiceClient customerServiceClient) {
        this.accountRepository = accountRepository;
        this.customerServiceClient = customerServiceClient;
    }

    @Override
    public AccountResponse createAccount(CreateAccountRequest request) {

        // Check if customer exists
        customerServiceClient.getCustomer(request.getCustomerId());

        // Check if customer already has the same account type
        if (accountRepository.existsByCustomerIdAndAccountType(
                request.getCustomerId(),
                request.getAccountType())) {

            throw new DuplicateResourceException(
                    "Customer already has this account type");
        }

        // Convert DTO to Entity
        Account account = AccountMapper.toEntity(request);

        // Generate account number
        account.setAccountNumber(generateAccountNumber());

        // Save account
        account = accountRepository.save(account);

        // Convert Entity to Response DTO
        return AccountMapper.toResponse(account);
    }

    @Override
    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        return AccountMapper.toResponse(account);
    }

    @Override
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Override
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {

        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(AccountMapper::toResponse)
                .toList();
    }

    @Override
    public AccountResponse updateBalance(Long id,
                                         UpdateBalanceRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        account.setBalance(request.getBalance());

        account = accountRepository.save(account);

        return AccountMapper.toResponse(account);
    }

    @Override
    public void deleteAccount(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        accountRepository.delete(account);
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }
}