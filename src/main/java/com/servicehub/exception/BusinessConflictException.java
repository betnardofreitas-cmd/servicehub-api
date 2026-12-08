package com.servicehub.exception;

/** Regra de negócio que conflita com o estado atual (ex.: avaliar duas vezes a mesma ordem). Gera 409. */
public class BusinessConflictException extends RuntimeException {
    public BusinessConflictException(String message) {
        super(message);
    }
}
