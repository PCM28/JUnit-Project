package com.example.demo.content.modules.account.domain.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
class AccountTest {

    @Test
    void testName() {
        Account account1 = new Account("Swiss", new BigDecimal("1000000"));
        assertEquals("Swiss", account1.getName());
    }

    @Test
    void testBalance() {
        Account account1 = new Account("Swiss", new BigDecimal("1000000.0"));
        assertEquals(1000000.0, account1.getBalance().doubleValue());
        assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
        assertTrue(account1.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void getName() {
      }

    @Test
    void getBalance() {
      }

    @Test
    void setName() {
      }

    @Test
    void setBalance() {
      }
}