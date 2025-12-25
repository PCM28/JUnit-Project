package com.example.demo.content.modules.account.domain.exception;

public class LessMoneyException extends RuntimeException {
  public LessMoneyException(String message) {
    super(message);
  }
}
