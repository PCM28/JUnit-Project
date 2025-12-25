package com.example.demo.content.modules.bank.domain.entity;

import com.example.demo.content.modules.account.domain.entity.Account;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class BankTest {

  ArrayList<Account> accounts;
  Bank bank;
  Account account1;
  Account account2;

  @BeforeEach
  void initMethodTest(TestInfo testInfo) {
    this.accounts = new ArrayList<>();
    this.bank = new Bank(accounts, "SwissBank");
    this.account1 = new Account(1L, "Swiss", new BigDecimal("10000.0"), bank);
    this.account2 = new Account(2L, "Germany", new BigDecimal("5000.0"), bank);
    log.info("Initializing test: {}", testInfo.getDisplayName());
  }

  @AfterEach
  void tearDown(TestInfo testInfo) {
      log.info("Test finished: {}", testInfo.getDisplayName());
  }

  @Test
  @DisplayName("Test transfer money")
  void testTransfer() {
    bank.transfer(account1, account2, new BigDecimal("2000.0"));
    assertEquals(7000.0, account2.getBalance().doubleValue());
    assertEquals(8000.0, account1.getBalance().doubleValue());
  }

  @Test
  @DisplayName("Test relation between bank and accounts")
  void testRelationBankAccounts() {

    bank.addAccount(account1);
    bank.addAccount(account2);

    bank.transfer(account1, account2, new BigDecimal("2000.0"));

    assertAll(
        () -> {
          assertEquals(7000.0, account2.getBalance().doubleValue());
        },
        () -> {
          assertEquals(8000.0, account1.getBalance().doubleValue());
        },
        () -> {
          assertEquals(2, bank.getAccounts().size());
        },
        () -> {
          assertEquals("SwissBank", account1.getBank().getName());
        },
        () -> {
          assertEquals("Swiss", account1.getName());
        },
        () -> {
          assertEquals(
              "Swiss",
              bank.getAccounts().stream()
                  .filter(c -> c.getName().equals("Swiss"))
                  .findFirst()
                  .get()
                  .getName());
        },
        () -> {
          assertEquals("Germany", bank.getAccounts().get(1).getName());
        },
        () -> {
          assertTrue(bank.getAccounts().contains(account2));
        },
        () -> {
          assertTrue(bank.getAccounts().stream().anyMatch(c -> c.getName().equals("Germany")));
        });
  }
}
