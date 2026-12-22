package com.retail.common.domain.exception;

public class DuplicateResourceException extends RuntimeException {
  public DuplicateResourceException(String message) { super(message); }
}
