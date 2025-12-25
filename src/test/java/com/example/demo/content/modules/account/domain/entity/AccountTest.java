package com.example.demo.content.modules.account.domain.entity;

import com.example.demo.content.modules.account.domain.exception.LessMoneyException;
import com.example.demo.content.modules.bank.domain.entity.Bank;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
class AccountTest {

    @Test
    void testName() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account account1 = new Account(1L,"Swiss", new BigDecimal("10000000.0"), bank);
        assertEquals("Swiss", account1.getName());
    }

    @Test
    void testBalance() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account account1 = new Account(1L,"Swiss", new BigDecimal("10000000.0"), bank);
        assertEquals(10000000.0, account1.getBalance().doubleValue());
        assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
        assertTrue(account1.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void testReferenceAccount() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account a1 = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        Account a2 = new Account(2L, "Germany", new BigDecimal("5000.0"), bank);
        assertNotEquals(a2, a1);
    }

    @Test
    void testDebit() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account account = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        account.debit(new BigDecimal("1000.0"));
        assertNotNull(account.getBalance());
        assertEquals(9000.0, account.getBalance().doubleValue());
        assertEquals("9000.0", account.getBalance().toPlainString());
    }

    @Test
    void testCredit() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account account = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        account.credit(new BigDecimal("1000.0"));
        assertNotNull(account.getBalance());
        assertEquals(11000.0, account.getBalance().doubleValue());
        assertEquals("11000.0", account.getBalance().toPlainString());
    }

    @Test
    void testLessMoneyExceptionAccount() {
        ArrayList<Account> accounts = new ArrayList<>();
        Bank bank = new Bank(accounts, "SwissBank");
        Account account = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
        Exception exception = assertThrows(LessMoneyException.class, ()->{
            account.debit(new BigDecimal("100000.0"));
        });
        assertEquals("Not enough money in account", exception.getMessage() );
    }

}