package com.example.demo.content.modules.account.domain.entity;

import com.example.demo.content.modules.account.domain.exception.LessMoneyException;
import com.example.demo.content.modules.bank.domain.entity.Bank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class Account {
    private Long id;
    private String name;
    private BigDecimal balance; // saldo
    private Bank bank;

    public void debit(BigDecimal amount) {
        BigDecimal newBalance = this.balance.subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) throw new LessMoneyException("Not enough money in account");
        this.balance = newBalance;
    }

    public void credit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

}
