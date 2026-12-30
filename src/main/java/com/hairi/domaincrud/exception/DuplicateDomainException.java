package com.hairi.domaincrud.exception;

public class DuplicateDomainException extends RuntimeException {
    public DuplicateDomainException(String message) {
        super(message);
    }
}
