package com.dynamiciq.auth.dao;

import com.dynamiciq.auth.entity.Account;
import com.dynamiciq.auth.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccountDao {

    private final AccountRepository accountRepository;

    public AccountDao(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Optional<Account> findById(UUID id) {
        return accountRepository.findById(id);
    }

    public Account save(Account account) {
        return accountRepository.save(account);
    }
}
