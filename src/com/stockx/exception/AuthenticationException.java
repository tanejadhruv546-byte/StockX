package com.stockx.exception;

/** Thrown for login / registration failures. */
public class AuthenticationException extends StockXException {
    public AuthenticationException(String message) {
        super(message);
    }
}
