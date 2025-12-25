package com.example.demo.content.modules.account.application.impl;

import com.example.demo.content.modules.account.domain.entity.Account;
import com.example.demo.content.modules.account.domain.repository.AccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class AccountServiceImpl {
    private final AccountRepository accountRepository;

    public void debit(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElseThrow( () -> new RuntimeException("Account with id: "+ accountId +" not found") );
        account.debit(amount);
        accountRepository.save(account);
    }

    public void credit(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId).orElseThrow( () -> new RuntimeException("Account with id: "+ accountId +" not found") );
        account.credit(amount);
        accountRepository.save(account);
    }
}
