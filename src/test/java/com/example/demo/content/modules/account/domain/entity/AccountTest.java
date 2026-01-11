package com.example.demo.content.modules.account.domain.entity;

import com.example.demo.content.modules.account.domain.exception.LessMoneyException;
import com.example.demo.content.modules.bank.domain.entity.Bank;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assumptions.assumeThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;

@Slf4j
class AccountTest {
  ArrayList<Account> accounts;
  Bank bank;
  Account account1;
  Account account2;

  private TestInfo testInfo;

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
    this.testInfo = testInfo;

    log.info("Initializing test: {}", testInfo.getDisplayName());
    log.info("Test name: {} - {} with the tags: {}", testInfo.getDisplayName(), testInfo.getTestMethod().orElse(null).getName(), testInfo.getTags());
  }

  @AfterEach
  void tearDown(TestInfo testInfo) {
    log.info("Test finished: {}", testInfo.getDisplayName());
    log.info("---------------------");
  }

  @Tag("account")
  @Nested
  @DisplayName("Testing account's attributes ")
  class AccountTestNameAndBalance {
    @Test
    @DisplayName("Test name")
    void testName(TestInfo testInfo) {
      if(testInfo.getDisplayName().contains("Test name")) log.info("do something with this tag");
      assertEquals("Swiss", account1.getName(), () -> "Name must be Swiss");
      assertNotNull(account1.getName(), () -> "Name must not be null");
    }

    @Test
    @DisplayName("Test balance")
    void testBalance() {
      assertEquals(10000.0, account1.getBalance().doubleValue(), () -> "Balance must be 10000.0, but received: " + account1.getBalance().doubleValue());
      assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
      assertTrue(
              account1.getBalance().compareTo(BigDecimal.ZERO) > 0, "Balance must be greater than zero");
    }

    @Test
    @Tag("account")
    @Tag("bank")
    @DisplayName("Test reference between accounts")
    void testReferenceAccount() {
      assertNotEquals(account2, account1);
    }
  }

  @Nested
  class AccountOperationsTest {

    @Tag("account")
    @Test
    @DisplayName("Test debit")
    void testDebit() {
      account1.debit(new BigDecimal("1000.0"));
      assertNotNull(account1.getBalance());
      assertEquals(9000.0, account1.getBalance().doubleValue());
      assertEquals("9000.0", account1.getBalance().toPlainString());
    }

    @Tag("account")
    @Test
    @DisplayName("Test credit")
    void testCredit() {
      account1.credit(new BigDecimal("1000.0"));
      assertNotNull(account1.getBalance());
      assertEquals(11000.0, account1.getBalance().doubleValue());
      assertEquals("11000.0", account1.getBalance().toPlainString());
    }

    @Tag("account")
    @Tag("error")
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

    @Tag("account")
    @Tag("bank")
    @Test
    @DisplayName("Test transfer between accounts")
    void testTransferAccounts() {
      bank.transfer(account1, account2, new BigDecimal("2000.0"));
      assertEquals(7000.0, account2.getBalance().doubleValue());
      assertEquals(8000.0, account1.getBalance().doubleValue());
    }

  }

  @Nested
  class OperatingSystemTest {
    @Test
    @EnabledOnOs(OS.WINDOWS)
    void testWindows() {}

    @Test
    @EnabledOnOs({OS.LINUX, OS.MAC})
    void testLinuxAndMac() {}

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void testNotWindows() {}
  }

  @Nested
  class JavaVersionTest {
    @Test
    @EnabledOnJre(JRE.JAVA_21)
    void testJdk21() {}

    @Test
    @DisabledOnJre(JRE.JAVA_17)
    void testNotJdk17() {}
  }

  @Nested
  class SystemPropertyTest {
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
  }

  @Nested
  class EnvironmentVariablesTest {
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
  }

  @Test
  @DisplayName("Test balance's account in DEV Environment")
  void testBalanceDev() {
    boolean esDev = "DEV".equalsIgnoreCase(System.getProperty("ENV"));
    assumeTrue(esDev, ()->"Test is only for development environment");
    assertNotNull(account1.getBalance());
    assertEquals(10000.0, account1.getBalance().doubleValue(), () -> "Balance must be 10000.0, but received: " + account1.getBalance().doubleValue());
    assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
    assertTrue(
            account1.getBalance().compareTo(BigDecimal.ZERO) > 0, "Balance must be greater than zero");
  }

  @Test
  @DisplayName("Test balance's account in DEV 2 Environment")
  void testBalanceDev2() {
    boolean esDev = "DEV".equalsIgnoreCase(System.getProperty("ENV"));
    assumingThat(esDev, ()-> {
      assertNotNull(account1.getBalance());
      assertEquals(10000.0, account1.getBalance().doubleValue(), () -> "Balance must be 10000.0, but received: " + account1.getBalance().doubleValue());
      assertFalse(account1.getBalance().compareTo(BigDecimal.ZERO) < 0);
      assertTrue(account1.getBalance().compareTo(BigDecimal.ZERO) > 0, "Balance must be greater than zero");
    });
  }

  @Nested
  class RepeatedlyTest{
    @DisplayName("Test debit account repeatedly")
    @RepeatedTest(value = 5, name = RepeatedTest.LONG_DISPLAY_NAME)
    void testDebitAccountRepeatedly() {
      account1.debit(new BigDecimal("1000.0"));
      assertNotNull(account1.getBalance());
      assertEquals(9000.0, account1.getBalance().doubleValue());
      assertEquals("9000.0", account1.getBalance().toPlainString());
    }

    @DisplayName("Test debit account repeatedly 2")
    @RepeatedTest(value = 5, name = RepeatedTest.LONG_DISPLAY_NAME)
    void testDebitAccountRepeatedly2(RepetitionInfo repetitionInfo) {
      if(repetitionInfo.getCurrentRepetition() == 2) log.info("Executing debit test for repetition: {}", repetitionInfo.getCurrentRepetition());
      account1.debit(new BigDecimal("1000.0"));
      assertNotNull(account1.getBalance());
      assertEquals(9000.0, account1.getBalance().doubleValue());
      assertEquals("9000.0", account1.getBalance().toPlainString());
    }

  }

  @Tag("param")
  @Nested
  class ParameterizedTests{
    @ParameterizedTest
    @ValueSource(strings = {"1000.0", "2000.0", "3000.0", "4000.0" , "10000.0"})
    void testDebitAccountParameterized(String balance) {
      account1.debit(new BigDecimal(balance));
      assertNotNull(account1.getBalance());
      assertTrue(account1.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }

    @ParameterizedTest(name = "Debiting {index} - {0} - {argumentsWithNames}")
    @ValueSource(strings = {"1000.0", "2000.0", "3000.0", "4000.0" , "10000.0"})
    void testDebitAccountParameterized2(String balance) {
      account1.debit(new BigDecimal(balance));
      assertNotNull(account1.getBalance());
      assertTrue(account1.getBalance().compareTo(BigDecimal.ZERO) > 0);
    }
  }

  @Nested
  @Tag("timeout")
  class ExampleTimeOutTests {
    @Test
    @Timeout(1)
    void timeoutTest() throws InterruptedException {
      TimeUnit.MILLISECONDS.sleep(100);
    }

    @Test
    @Timeout(value = 1000, unit = TimeUnit.MILLISECONDS)
    void timeoutTest2() throws InterruptedException {
      TimeUnit.MILLISECONDS.sleep(1100);
    }

    @Test
    void timeoutAssertionsTest() {
      assertTimeout(Duration.ofSeconds(5), () -> TimeUnit.MILLISECONDS.sleep(5500));
    }
  }

}
