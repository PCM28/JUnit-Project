package com.example.demo.content.modules.bank.domain.entity;

import com.example.demo.content.modules.account.domain.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Bank {
    private List<Account> accounts;
    private String name;

    public void transfer(Account a1From, Account a2To, BigDecimal amount) {
        a1From.debit(amount);
        a2To.credit(amount);
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }
}
