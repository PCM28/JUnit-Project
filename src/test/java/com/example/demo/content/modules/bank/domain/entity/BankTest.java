package com.example.demo.content.modules.bank.domain.entity;

import com.example.demo.content.modules.account.domain.entity.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class BankTest {

    @Test
    void testTransfer() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");

        Account a1 = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        Account a2 = new Account(2L, "Germany", new BigDecimal("5000.0"), bank);

        bank.transfer(a1, a2, new BigDecimal("2000.0"));
        assertEquals(7000.0, a2.getBalance().doubleValue());
        assertEquals(8000.0, a1.getBalance().doubleValue());
    }

    @Test
    void testRelationBankAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");

        Account a1 = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        Account a2 = new Account(2L, "Germany", new BigDecimal("5000.0"), bank);

        bank.addAccount(a1);
        bank.addAccount(a2);

        bank.transfer(a1, a2, new BigDecimal("2000.0"));

        assertAll(
                ()->{assertEquals(7000.0, a2.getBalance().doubleValue());},
                ()->{assertEquals(8000.0, a1.getBalance().doubleValue());},
                ()->{assertEquals(2, bank.getAccounts().size());},
                ()->{assertEquals("SwissBank", a1.getBank().getName());},
                ()->{assertEquals("Swiss", a1.getName());},
                ()->{assertEquals("Swiss", bank.getAccounts().stream().filter(c -> c.getName().equals("Swiss")).findFirst().get().getName());},
                ()->{assertEquals("Germany", bank.getAccounts().get(1).getName());},
                ()->{assertTrue(bank.getAccounts().contains(a2));},
                ()->{assertTrue(bank.getAccounts().stream().anyMatch(c -> c.getName().equals("Germany")));}
        );
    }
}