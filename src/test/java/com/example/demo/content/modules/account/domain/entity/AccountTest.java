package com.example.demo.content.modules.account.domain.entity;

import com.example.demo.content.modules.account.domain.exception.LessMoneyException;
import com.example.demo.content.modules.bank.domain.entity.Bank;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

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
    assertEquals(10000.0, account1.getBalance().doubleValue(), () -> "Balance must be 10000.0, but received: " + account1.getBalance().doubleValue());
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

  @Test
  @EnabledOnOs(OS.WINDOWS)
  void testWindows() {}

  @Test
  @EnabledOnOs({OS.LINUX, OS.MAC})
  void testLinuxAndMac() {}

  @Test
  @DisabledOnOs(OS.WINDOWS)
  void testNotWindows() {}

  @Test
  @EnabledOnJre(JRE.JAVA_21)
  void testJdk21() {}

  @Test
  @DisabledOnJre(JRE.JAVA_17)
  void testNotJdk17() {}

  @Test
  void printSystemProperty() {
    Properties properties = System.getProperties();
    properties.forEach((key, value) -> log.info("{}: {}", key, value));
  }

  @Test
  @EnabledIfSystemProperty(named = "java.version", matches = ".*21.*")
  void testJava21Version() {}

  @Test
  @DisabledIfSystemProperty(named = "os.arch", matches = ".*32.*")
  void testNot32BitArchitecture() {}

  @Test
  @EnabledIfSystemProperty(named = "os.reach", matches = ".*32.*")
  void test32BitArchitecture() {}

  @Test
  @EnabledIfEnvironmentVariable(named = "user.name", matches = "34687")
  void testUserName() {}

  @Test
  @EnabledIfSystemProperty(named = "ENV", matches = "dev")
  void testEnvironment() {}

  @Test
  void printEnvironmentVariables() {
    Map<String, String> env = System.getenv();
    env.forEach((key, value) -> log.info("{}: {}", key, value));
  }

  @Test
  @EnabledIfEnvironmentVariable(named = "JAVA_HOME", matches = ".*jdk-21.0.8,*")
  void testJavaHome() {}

  @Test
  @EnabledIfEnvironmentVariable(named = "NUMBER_OF_PROCESSORS", matches = "8")
  void testNumberOfProcessors() {}

  @Test
  @EnabledIfEnvironmentVariable(named = "ENVIRONMENT", matches = "dev")
  void testDevelopmentEnvironment() {}

  @Test
  @DisabledIfEnvironmentVariable(named = "ENVIRONMENT", matches = "prod")
  void testProductionEnvironment() {}

  @Test
  @DisplayName("Test balance's account in DEV Environment")
  void testBalanceDev() {
    boolean esDev = "DEV".equalsIgnoreCase(System.getProperty("ENV"));
    assumeTrue(esDev, ()->"Test is only for development environment");
    assertEquals(10000.0, account1.getBalance().doubleValue(), () -> "Balance must be 10000.0, but received: " + account1.getBalance().doubleValue());
    assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
    assertTrue(
            account1.getBalance().compareTo(BigDecimal.ZERO) > 0, "Balance must be greater than zero");
  }

}
