package com.makerchecker.fundtransfer.service;

import com.makerchecker.fundtransfer.dto.AccountRequest;
import com.makerchecker.fundtransfer.dto.AccountResponse;
import com.makerchecker.fundtransfer.entity.Account;
import com.makerchecker.fundtransfer.exception.AccountAlreadyExistsException;
import com.makerchecker.fundtransfer.exception.AccountNotFoundException;
import com.makerchecker.fundtransfer.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse createAccount(AccountRequest request) {
        if (accountRepository.count() > 0) {
            throw new AccountAlreadyExistsException("Maker account already exists");
        }

        Account account = new Account();
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setBalance(request.getBalance());
        account.setAvailableBalance(request.getBalance());

        Account saved = accountRepository.save(account);

        return toResponse(saved);
    }

    public AccountResponse getAccount() {
        Account account = accountRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Maker account not found"));
        return toResponse(account);
    }

    Account getAccountEntity() {
        return accountRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Maker account not found"));
    }

    void saveAccount(Account account) {
        accountRepository.save(account);
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getBalance(),
                account.getAvailableBalance()
        );
    }
}
