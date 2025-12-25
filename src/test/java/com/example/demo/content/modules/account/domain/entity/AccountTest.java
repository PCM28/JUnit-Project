package com.example.demo.content.modules.account.domain.entity;

import com.example.demo.content.modules.account.domain.exception.LessMoneyException;
import com.example.demo.content.modules.bank.domain.entity.Bank;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class AccountTest {
  ArrayList<Account> accounts;
  Bank bank;
  Account account1;
  Account account2;

  @BeforeAll
  static void beforeAll() {
    log.info("--------------------- Initializing tests ---------------------");
  }

  @AfterAll
  static void afterAll() {
    log.info("--------------------- Finishing tests ---------------------");
  }

  @BeforeEach
  void initMethodTest(TestInfo testInfo) {
    this.accounts = new ArrayList<>();
    this.bank = new Bank(accounts, "SwissBank");
    this.account1 = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
    this.account2 = new Account(2L, "Swiss", new BigDecimal("5000.0"), bank);
    log.info("Initializing test: {}", testInfo.getDisplayName());
  }

  @AfterEach
  void tearDown(TestInfo testInfo) {
    log.info("Test finished: {}", testInfo.getDisplayName());
    log.info("---------------------");
  }

  @Test
  @DisplayName("Test name's account")
  void testName() {
    assertEquals("Swiss", account1.getName(), () -> "Name must be Swiss");
    assertNotNull(account1.getName(), () -> "Name must not be null");
  }

  @Test
  @DisplayName("Test balance's account")
  void testBalance() {
    assertEquals(10000.0, account1.getBalance().doubleValue());
    assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
    assertTrue(
        account1.getBalance().compareTo(BigDecimal.ZERO) > 0, "Balance must be greater than zero");
  }

  @Test
  @DisplayName("Test reference between accounts")
  void testReferenceAccount() {
    assertNotEquals(account2, account1);
  }

  @Test
  @DisplayName("Test debit")
  void testDebit() {
    account1.debit(new BigDecimal("1000.0"));
    assertNotNull(account1.getBalance());
    assertEquals(9000.0, account1.getBalance().doubleValue());
    assertEquals("9000.0", account1.getBalance().toPlainString());
  }

  @Test
  @DisplayName("Test credit")
  void testCredit() {
    account1.credit(new BigDecimal("1000.0"));
    assertNotNull(account1.getBalance());
    assertEquals(11000.0, account1.getBalance().doubleValue());
    assertEquals("11000.0", account1.getBalance().toPlainString());
  }

  @Test
  @Disabled
  @DisplayName("Test Less Money Exception")
  void testLessMoneyExceptionAccount() {
    fail();
    Exception exception =
        assertThrows(
            LessMoneyException.class,
            () -> {
              account1.debit(new BigDecimal("100000.0"));
            });
    assertEquals("Not enough money in account", exception.getMessage());
  }
}
